import hu.blackbelt.judo.meta.esm.namespace.*;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import org.eclipse.emf.compare.*;
import org.eclipse.emf.compare.merge.*;
import org.eclipse.emf.compare.scope.DefaultComparisonScope;
import org.eclipse.emf.compare.utils.UseIdentifiers;
import org.eclipse.emf.compare.match.*;
import org.eclipse.emf.compare.match.eobject.*;
import org.eclipse.emf.compare.match.impl.*;
import org.eclipse.emf.compare.diff.*;
import org.eclipse.emf.compare.postprocessor.*;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.*;
import java.io.File;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.BasicMonitor;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class CompareSpike {
  static void p(String s){ System.out.println(s); }
  static long ms(long t){ return (System.nanoTime()-t)/1_000_000; }
  static EsmModel load(String f) throws Exception { return EsmModel.loadEsmModel(EsmModel.LoadArguments.esmLoadArgumentsBuilder().file(new File(f)).validateModel(false)); }
  static void save(EsmModel m, String f) throws Exception { try (var out = new java.io.FileOutputStream(f)) { m.getResource().save(out, Map.of()); } }
  static Model root(EsmModel m){ return (Model) m.getResource().getContents().get(0); }
  static Package pkg(Model m, String n){ return (Package) m.getElements().stream().filter(e->n.equals(e.getName())).findFirst().get(); }
  static EntityType ent(Model m, String n){ return (EntityType) pkg(m,"entities").getElements().stream().filter(e->n.equals(e.getName())).findFirst().get(); }
  static String name(EObject o){ return o instanceof NamedElement n && n.getName()!=null ? n.getName() : o.eClass().getName(); }
  static String fqn(EObject o){ Deque<String> d=new ArrayDeque<>(); for(EObject x=o;x!=null&&!(x instanceof Model);x=x.eContainer()) d.push(name(x)); return String.join("::",d); }
  static EMFCompare compare(){ return EMFCompare.builder().build(); }
  static Comparison cmp(Notifier l, Notifier r, Notifier o){ return compare().compare(new DefaultComparisonScope(l,r,o)); }
  static String line(Diff d){
    EObject owner = d.getMatch().getLeft()!=null? d.getMatch().getLeft(): d.getMatch().getRight()!=null? d.getMatch().getRight(): d.getMatch().getOrigin();
    String what = d instanceof ReferenceChange rc ? rc.getReference().getName()+" "+name(rc.getValue()) : d instanceof AttributeChange ac ? ac.getAttribute().getName()+"="+ac.getValue() : d.eClass().getName();
    return d.getSource()+" "+d.getKind()+" "+fqn(owner)+"."+what;
  }
  static void summary(Comparison c){
    Map<String,Long> k = c.getDifferences().stream().collect(Collectors.groupingBy(d->d.getKind()+"/"+d.eClass().getName(), TreeMap::new, Collectors.counting()));
    p("  diffs="+c.getDifferences().size()+" "+k+" conflicts="+c.getConflicts().size()+" (real="+c.getConflicts().stream().filter(x->x.getKind()==ConflictKind.REAL).count()+")");
  }

  public static void main(String[] a) throws Exception {
    // --- prepare versions from origin
    Files.copy(Path.of("origin.model"), Path.of("left.model"), StandardCopyOption.REPLACE_EXISTING);
    Files.copy(Path.of("origin.model"), Path.of("right.model"), StandardCopyOption.REPLACE_EXISTING);
    Files.copy(Path.of("origin.model"), Path.of("conflict.model"), StandardCopyOption.REPLACE_EXISTING);

    EsmModel L = load("left.model");   // "alice": rename Rack->RackUnit, reorder FaultRegistryError to 0, relocate Address to measures? create mapped TO
    Model lm = root(L);
    ent(lm,"Rack").setName("RackUnit");
    EsmUtils.move(ent(lm,"FaultRegistryError"), 0);
    EsmUtils.createMappedTransferObject(pkg(lm,"entities"), ent(lm,"RackUnit"));
    save(L,"left.model");

    EsmModel R = load("right.model");  // "bob": delete Brand (generic delete), add attribute to Item
    Model rm = root(R);
    EsmUtils.delete(ent(rm,"Brand"));
    int fixed = 0; // spike workaround: drop references to objects the typed delete detached
    for (Iterator<EObject> it = rm.eAllContents(); it.hasNext();) { EObject e = it.next(); for (EReference r : e.eClass().getEAllReferences()) { if (r.isContainment()||r.isContainer()||r.isDerived()||r.isTransient()||!r.isChangeable()) continue; Object v=e.eGet(r);
      if (v instanceof List<?> l) { for (Object x : new ArrayList<>(l)) if (x instanceof EObject eo && eo.eResource()==null) { ((List<?>) l).remove(x); fixed++; } }
      else if (v instanceof EObject eo && eo.eResource()==null) { e.eUnset(r); fixed++; } } }
    p("  [spike] EsmUtils.delete(Brand) left "+fixed+" references to detached objects (bug in delete helper)");
    EsmUtils.createAttribute(ent(rm,"Item")).setName("bobNote");
    save(R,"right.model");

    EsmModel C = load("conflict.model"); // "carol": rename Rack differently
    ent(root(C),"Rack").setName("Shelf");
    save(C,"conflict.model");

    // --- T1: 2-way (commit message: working copy vs HEAD)
    p("== T1 2-way compare origin vs left (Alice's working copy)");
    EsmModel O = load("origin.model"); L = load("left.model");
    for (int i=0;i<3;i++){ long t=System.nanoTime(); Comparison c = cmp(L.getResourceSet(), O.getResourceSet(), null); p("  run "+(i+1)+": "+ms(t)+" ms"); if(i==2){ summary(c); c.getDifferences().stream().filter(d->d.getRequires().isEmpty()).limit(12).forEach(d->p("    "+line(d))); } }

    // --- T2: 3-way, non-conflicting (Alice=left, Bob=right, origin)
    p("== T2 3-way origin / left(Alice) / right(Bob), merge Bob into Alice");
    O = load("origin.model"); L = load("left.model"); R = load("right.model");
    long t=System.nanoTime(); Comparison c3 = cmp(L.getResourceSet(), R.getResourceSet(), O.getResourceSet()); p("  compare: "+ms(t)+" ms"); summary(c3);
    List<Diff> fromRight = c3.getDifferences().stream().filter(d->d.getSource()==DifferenceSource.RIGHT).toList();
    IMerger.Registry reg = IMerger.RegistryImpl.createStandaloneInstance();
    t=System.nanoTime(); new BatchMerger(reg).copyAllRightToLeft(fromRight, new BasicMonitor()); p("  merge right->left: "+ms(t)+" ms ("+fromRight.size()+" diffs)");
    Model merged = root(L);
    boolean brandGone = pkg(merged,"entities").getElements().stream().noneMatch(e->"Brand".equals(e.getName()));
    boolean bobNote = ent(merged,"Item").getAttributes().stream().anyMatch(x->"bobNote".equals(x.getName()));
    boolean aliceKept = pkg(merged,"entities").getElements().stream().anyMatch(e->"RackUnit".equals(e.getName())) && "FaultRegistryError".equals(pkg(merged,"entities").getElements().get(0).getName());
    p("  merged: Brand deleted="+brandGone+" bobNote added="+bobNote+" Alice's rename+reorder kept="+aliceKept);
    // dangling refs after merge?
    long dangling = 0; for (Iterator<EObject> it = merged.eAllContents(); it.hasNext();) { EObject e = it.next(); for (EReference r : e.eClass().getEAllReferences()) { if (r.isContainment()||r.isDerived()||r.isTransient()) continue; Object v=e.eGet(r,false); for (Object x : v instanceof List<?> l? l : v==null? List.of(): List.of(v)) if (x instanceof EObject eo && (eo.eIsProxy() || eo.eResource()==null)) dangling++; } }
    p("  dangling/unattached refs in merged model: "+dangling);
    save(L,"merged.model");

    // --- T3: real conflict
    p("== T3 3-way origin / left(Alice: Rack->RackUnit) / conflict(Carol: Rack->Shelf)");
    O = load("origin.model"); L = load("left.model"); C = load("conflict.model");
    t=System.nanoTime(); Comparison cc = cmp(L.getResourceSet(), C.getResourceSet(), O.getResourceSet()); p("  compare: "+ms(t)+" ms"); summary(cc);
    cc.getConflicts().stream().filter(x->x.getKind()==ConflictKind.REAL).limit(3).forEach(x->p("    REAL conflict: "+x.getDifferences().stream().map(CompareSpike::line).toList()));
  }
}
