import hu.blackbelt.judo.meta.esm.namespace.*;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.runtime.*;
import org.eclipse.emf.common.command.*;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.change.*;
import org.eclipse.emf.ecore.resource.*;
import org.eclipse.emf.ecore.xmi.impl.*;
import org.eclipse.emf.transaction.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.eclipse.emf.ecore.util.EcoreUtil;

public class TxSpike {
  static void p(String s){ System.out.println(s); }
  static long ms(long t){ return (System.nanoTime()-t)/1_000_000; }
  static EsmModel load(String f) throws Exception { return EsmModel.loadEsmModel(EsmModel.LoadArguments.esmLoadArgumentsBuilder().file(new File(f)).validateModel(false)); }
  static byte[] bytes(Resource r) throws IOException { ByteArrayOutputStream o=new ByteArrayOutputStream(); r.save(o, Map.of()); return o.toByteArray(); }
  static Model root(EsmModel m){ return (Model) m.getResource().getContents().get(0); }
  static Package pkg(Model m,String n){ return (Package) m.getElements().stream().filter(e->n.equals(e.getName())).findFirst().get(); }
  static EntityType ent(Model m,String n){ return (EntityType) pkg(m,"entities").getElements().stream().filter(e->n.equals(e.getName())).findFirst().get(); }

  /** Pattern: one unit of work = several EsmUtils calls in one RecordingCommand. */
  static class Unit extends RecordingCommand {
    final Runnable work; Unit(TransactionalEditingDomain d, String label, Runnable work){ super(d,label); this.work=work; }
    protected void doExecute(){ work.run(); }
    ChangeDescription changes(){ return lastCommitted; }
  }
  static Unit unit(TransactionalEditingDomain d, String label, Runnable work){ return new Unit(d,label,work); }

  static ChangeDescription lastCommitted;
  static EObject EcoreUtil2root(EObject x){ EObject r=x; while (r.eContainer()!=null) r=r.eContainer(); return r; }
  /** spike workaround for the EsmUtils.delete bug: drop refs to objects the typed delete detached */
  static void sweep(Model m){ for (Iterator<EObject> it = m.eAllContents(); it.hasNext();) { EObject e = it.next(); for (EReference r : e.eClass().getEAllReferences()) { if (r.isContainment()||r.isContainer()||r.isDerived()||r.isTransient()||!r.isChangeable()) continue; Object v=e.eGet(r);
      if (v instanceof List<?> l) { for (Object x : new ArrayList<>(l)) if (x instanceof EObject eo && eo.eResource()==null) ((List<?>) l).remove(x); }
      else if (v instanceof EObject eo && eo.eResource()==null) e.eUnset(r); } } }
  public static void main(String[] a) throws Exception {
    EsmModel esm = load("origin.model");
    Resource res = esm.getResource();
    long t=System.nanoTime();
    TransactionalEditingDomain d = TransactionalEditingDomain.Factory.INSTANCE.createEditingDomain(esm.getResourceSet());
    p("== T0 editing domain on the EsmModel ResourceSet (no OSGi): "+ms(t)+" ms");

    // trigger: Designer-like follow-up (here: count), and a pre-commit veto hook
    List<String> log = new ArrayList<>();
    // post-commit listener: the journal hook, gets each committed transaction's ChangeDescription
    d.addResourceSetListener(new ResourceSetListenerImpl(){
      @Override public boolean isPostcommitOnly(){ return true; }
      @Override public void resourceSetChanged(ResourceSetChangeEvent e){ if (e.getTransaction()!=null && e.getTransaction().getChangeDescription()!=null) lastCommitted = e.getTransaction().getChangeDescription(); }
    });
    d.addResourceSetListener(new ResourceSetListenerImpl(){
      @Override public boolean isPrecommitOnly(){ return true; }
      @Override public Command transactionAboutToCommit(ResourceSetChangeEvent e) throws RollbackException {
        log.add("pre-commit: "+e.getNotifications().size()+" notifications");
        if (Boolean.TRUE.equals(e.getTransaction().getOptions().get("veto"))) throw new RollbackException(org.eclipse.core.runtime.Status.CANCEL_STATUS);
        return null;
      }
    });
    byte[] before = bytes(res);
    Model m = root(esm);

    // T1: cascade delete Address (Edapt undo failed on this) as one unit; undo must be exact
    CommandStack cs = d.getCommandStack();
    t=System.nanoTime();
    cs.execute(unit(d, "delete entities::Address", () -> { EsmUtils.delete(ent(m,"Address")); sweep(m); }));
    p("== T1 unit 'delete Address' executed: "+ms(t)+" ms; canUndo="+cs.canUndo()+" "+log);
    byte[] afterDelete = bytes(res);
    t=System.nanoTime(); cs.undo(); p("   undo: "+ms(t)+" ms, byte-identical to before: "+Arrays.equals(before, bytes(res)));
    t=System.nanoTime(); cs.redo(); p("   redo: "+ms(t)+" ms, byte-identical to after delete: "+Arrays.equals(afterDelete, bytes(res)));
    cs.undo();

    // T2: multi-call unit with reorder + create + rename; undo exact
    cs.execute(unit(d, "rename Rack, move FaultRegistryError, add mapped TO", () -> {
      ent(m,"Rack").setName("RackUnit");
      EsmUtils.move(ent(m,"FaultRegistryError"), 0);
      EsmUtils.createMappedTransferObject(pkg(m,"entities"), ent(m,"RackUnit"));
    }));
    byte[] afterT2 = bytes(res);
    cs.undo(); p("== T2 3-call unit (rename+reorder+create) undo exact: "+Arrays.equals(before, bytes(res)));
    cs.redo(); p("   redo exact: "+Arrays.equals(afterT2, bytes(res)));
    cs.undo();

    // T3: failure in the middle of a unit -> automatic rollback
    try {
      cs.execute(unit(d, "failing unit", () -> {
        ent(m,"Rack").setName("Half");
        EsmUtils.addSuperType(ent(m,"Rack"), ent(m,"Rack")); // throws: cycle
      }));
    } catch (Exception e) { p("   execute threw: "+e); }
    p("== T3 exception inside unit -> model unchanged: "+Arrays.equals(before, bytes(res))+", canUndo="+cs.canUndo()+" (should be false after undo of T2? undo stack top="+cs.getUndoCommand()+")");

    // T4: veto in pre-commit (e.g. EVL errors) -> rollback
    try { ((TransactionalCommandStack) cs).execute(unit(d, "vetoed", () -> ent(m,"Rack").setName("Vetoed")), Map.of("veto", Boolean.TRUE)); } catch (Exception e) { p("   execute threw: "+e); }
    p("== T4 pre-commit veto -> model unchanged: "+Arrays.equals(before, bytes(res)));

    // T5: persist a unit's ChangeDescription (journal), new JVM-like reload, apply undo from file
    Map<EObject,String> idsBefore = new IdentityHashMap<>(); for (Iterator<EObject> it = res.getAllContents(); it.hasNext();) { EObject e = it.next(); idsBefore.put(e, ((org.eclipse.emf.ecore.xmi.XMLResource) res).getID(e)); }
    Unit del = unit(d, "delete entities::Brand", () -> { EsmUtils.delete(ent(m,"Brand")); sweep(m); });
    cs.execute(del);
    byte[] afterBrand = bytes(res);
    try (var o = new FileOutputStream("after-brand.model")) { o.write(afterBrand); }
    try (var o = new FileOutputStream("origin-copy.model")) { o.write(before); }
    ChangeDescription cd = del.changes();   // describes how to get BACK to before
    p("== T5 change description of 'delete Brand': objectChanges="+cd.getObjectChanges().size()+" objectsToAttach="+cd.getObjectsToAttach().size());
    // save journal entry as XMI next to the model (references model elements by xmi:id)
    URI jUri = URI.createFileURI(new File("after-brand.model.undo").getAbsolutePath());
    d.runExclusive(() -> {}); // read-only ok
    org.eclipse.emf.transaction.impl.InternalTransactionalEditingDomain id = (org.eclipse.emf.transaction.impl.InternalTransactionalEditingDomain) d;
    cs.execute(unit(d, "set uri", () -> res.setURI(URI.createFileURI(new File("after-brand.model").getAbsolutePath()))));
    ResourceSet journalRs = new org.eclipse.emf.ecore.resource.impl.ResourceSetImpl();
    journalRs.getResourceFactoryRegistry().getExtensionToFactoryMap().put("xmi", new XMIResourceFactoryImpl(){ public Resource createResource(URI u){ return new XMIResourceImpl(u){ protected boolean useUUIDs(){ return true; } }; } });
    Resource j = journalRs.createResource(jUri.appendFileExtension("xmi"));
    // copy so the live command keeps its own description
    // TransactionChangeDescription is a composite (not serializable as is): fold it into a plain ChangeDescription copy
    ChangeDescription plain = ChangeFactory.eINSTANCE.createChangeDescription();
    if (cd instanceof org.eclipse.emf.transaction.util.CompositeChangeDescription ccd) { /* single child in practice */ }
    ChangeDescription src = cd;
    if (cd.getClass().getName().contains("Composite")) { try { var f = cd.getClass().getSuperclass().getDeclaredField("changes"); f.setAccessible(true); List<?> ch = (List<?>) f.get(cd); p("   composite children: "+ch.size()); src = (ChangeDescription) ch.get(0); } catch (Exception ex) { try { var f = cd.getClass().getDeclaredField("changes"); f.setAccessible(true); List<?> ch=(List<?>) f.get(cd); p("   composite children: "+ch.size()); src=(ChangeDescription) ch.get(0);} catch(Exception ex2){ p("   reflect fail "+ex2); } } }
    p("   change description class: "+cd.getClass().getSimpleName()+" -> using "+src.getClass().getSimpleName()+" objectChanges="+src.getObjectChanges().size()+" objectsToAttach="+src.getObjectsToAttach().size());
    // detached (deleted) objects must live in the journal: put their roots into objectsToAttach (containment)
    java.util.Set<EObject> roots = new LinkedHashSet<>();
    for (Iterator<EObject> it = src.eAllContents(); it.hasNext();) { EObject e = it.next(); for (EObject x : e.eCrossReferences()) { EObject r = EcoreUtil2root(x); if (r.eResource()==null && r != src) roots.add(r); } }
    // keep original xmi:ids: XMLResource keeps ids of detached objects in getEObjectToIDMap? use EcoreUtil.getURI fragments recorded before delete
    Map<EObject,String> ids = new IdentityHashMap<>();
    for (EObject r : roots) { for (Iterator<EObject> it = EcoreUtil.getAllContents(Collections.singleton(r)); it.hasNext();) { EObject e = it.next(); String xid = ((org.eclipse.emf.ecore.xmi.XMLResource) res).getID(e); if (xid == null) xid = idsBefore.get(e); if (xid != null) ids.put(e, xid); } }
    p("   ids known for detached objects: "+ids.size());
    src.getObjectsToAttach().addAll(roots);
    for (var en : ids.entrySet()) ((org.eclipse.emf.ecore.xmi.XMLResource) j).setID(en.getKey(), en.getValue());
    p("   detached roots moved into journal: "+roots.size());
    j.getContents().add(src);
    t=System.nanoTime(); j.save(Map.of()); p("   journal saved: "+ms(t)+" ms, "+new File(jUri.appendFileExtension("xmi").toFileString()).length()+" bytes");

    // fresh session: load model as saved (after delete) + journal, applyAndReverse -> before
    EsmModel esm2 = load("after-brand.model");
    ResourceSet rs2 = esm2.getResourceSet();
    rs2.getResourceFactoryRegistry().getExtensionToFactoryMap().put("xmi", new XMIResourceFactoryImpl(){ public Resource createResource(URI u){ return new XMIResourceImpl(u){ protected boolean useUUIDs(){ return true; } }; } });
    ChangePackage.eINSTANCE.eClass();
    Resource j2 = rs2.getResource(jUri.appendFileExtension("xmi"), true);
    ChangeDescription cd2 = (ChangeDescription) j2.getContents().get(0);
    long unresolved = 0; for (Iterator<EObject> it = j2.getAllContents(); it.hasNext();) { EObject e = it.next(); for (EObject x : e.eCrossReferences()) if (x.eIsProxy()) unresolved++; }
    t=System.nanoTime(); cd2.applyAndReverse(); 
    byte[] restored = bytes(esm2.getResource());
    p("   fresh-session undo from journal: "+ms(t)+" ms, unresolved refs="+unresolved+", byte-identical to before: "+Arrays.equals(before, restored));
    { var a1 = new TreeSet<>(Arrays.asList(new String(before).split("\n"))); var a2 = new TreeSet<>(Arrays.asList(new String(restored).split("\n")));
      var miss = new TreeSet<>(a1); miss.removeAll(a2); var extra = new TreeSet<>(a2); extra.removeAll(a1);
      p("   order-insensitive: lines missing="+miss.size()+" extra="+extra.size()); miss.stream().limit(3).forEach(x->p("     - "+x.trim())); extra.stream().limit(3).forEach(x->p("     + "+x.trim())); }
    if (!Arrays.equals(before, restored)) { String s1=new String(before), s2=new String(restored); int i=0; while(i<Math.min(s1.length(),s2.length())&&s1.charAt(i)==s2.charAt(i)) i++; p("   first diff at char "+i+": "+s1.substring(Math.max(0,i-80),Math.min(s1.length(),i+80)).replace('\n',' ')+"\n   vs "+s2.substring(Math.max(0,i-80),Math.min(s2.length(),i+80)).replace('\n',' ')); }
    // and redo: cd2 is now reversed -> applying again gives after-brand
    cd2.applyAndReverse();
    p("   fresh-session redo from same journal: byte-identical to after delete: "+Arrays.equals(afterBrand, bytes(esm2.getResource())));
  }
}
