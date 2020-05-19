package hu.blackbelt.judo.meta.esm.preview;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.transaction.ResourceSetListener;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.sirius.tree.DTree;
import org.eclipse.sirius.tree.DTreeItem;
import org.eclipse.sirius.tree.ui.tools.api.editor.DTreeEditor;
import org.eclipse.sirius.ui.business.api.session.SessionEditorInput;
import org.eclipse.swt.SWT;
import org.eclipse.swt.browser.Browser;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IPartListener;
import org.eclipse.ui.ISelectionListener;
import org.eclipse.ui.IViewSite;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.ViewPart;
import com.google.common.base.Objects;

import hu.blackbelt.judo.meta.esm.preview.BrowserAccess.BrowserContentInitializer;
import hu.blackbelt.judo.meta.esm.preview.html.BodyTagRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.CssRenderer;
import hu.blackbelt.judo.meta.esm.preview.processors.ContainerProcessor;
import hu.blackbelt.judo.meta.esm.preview.processors.TransferObjectTableProcessor;
import hu.blackbelt.judo.meta.esm.preview.processors.VisualElementProcessor;
import hu.blackbelt.judo.meta.esm.preview.processors.VisualElementRenderer;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;


public class EsmPreviewOutlineView extends ViewPart {

	long lastRender = 0;
	
	private class PreviewPartDTreeListener implements IPartListener {

		@Override
		public void partOpened(IWorkbenchPart part) {
			if (part instanceof DTreeEditor) {
				DTreeEditor dTreeEditor = (DTreeEditor) part;
				if (isEsmTree(dTreeEditor)) {
					try {
						System.out.println("Opened ESM part: " + part.getTitle());
						PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().showView(EsmPreviewOutlineView.VIEW_ID);
						setSelectedItem(dTreeEditor, null);
						addResourceListener(dTreeEditor);
					} catch (PartInitException e) {
					}					
				}
			}
		}

		@Override
		public void partDeactivated(IWorkbenchPart part) {
			if (part instanceof DTreeEditor) {
				DTreeEditor dTreeEditor = (DTreeEditor) part;
				if (isEsmTree(dTreeEditor)) {
					System.out.println("Deactivate ESM part: " + part.getTitle());
				}
			}
		}

		@Override
		public void partClosed(IWorkbenchPart part) {
			if (part instanceof DTreeEditor) {
				DTreeEditor dTreeEditor = (DTreeEditor) part;
				if (isEsmTree(dTreeEditor)) {
					System.out.println("Close ESM Part: " + part.getTitle() + " " + part.getTitle());
					if (currentEditor == part) {
						setSelectedItem(null, null);
					}
					removeResourceLisitener(dTreeEditor);
				}
			}
		}

		@Override
		public void partBroughtToTop(IWorkbenchPart part) {
			// System.out.println("Top: " + part.getTitle());
		}

		@Override
		public void partActivated(IWorkbenchPart part) {
			// System.out.println("Activate part: " + part.getTitle());
			DTreeItem selected = null;
			if (part instanceof DTreeEditor) {
				DTreeEditor dTreeEditor = (DTreeEditor) part;
				
				if (isEsmTree(dTreeEditor)) {
					System.out.println("Activate ESM part: " + part.getTitle());					
					selected = getSelectedItem(dTreeEditor);
					if (!Objects.equal(selected, currentItem)) {
						setSelectedItem(dTreeEditor, selected);				
					} else if (!Objects.equal(dTreeEditor, currentEditor)) {
						setSelectedItem(dTreeEditor, null);										
					}
					if (!resourceListeners.containsKey(part)) {
						addResourceListener(dTreeEditor);									
					}					
				}
			}
		}
	}

	public static final String VIEW_ID = "hu.blackbelt.judo.meta.esm.preview.outline";
	private IPartListener partListener;
	private Composite page;
	private BrowserAccess browser;
	ISelectionListener selectionListener;
	PagePreview pagePreview = new PagePreview();	

	volatile private boolean initialized = false;	
	volatile DTreeEditor currentEditor;
	volatile DTreeItem currentItem;
	volatile boolean browserIsReady = false;
	volatile int width = 1280 + 50;

	public EsmPreviewOutlineView() {
		this.partListener = new PreviewPartDTreeListener();
		PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().addPartListener(partListener);
	}
	
	@Override
	public void init(IViewSite site) throws PartInitException {
		super.init(site);
		addSelectionListener();
	}

	public boolean isEsmTree(DTreeEditor editor) {
		EsmModelResolver esmModelResolver;
		try {
			esmModelResolver = new EsmModelResolver(editor);
			if (esmModelResolver.getEsmModel() != null) {
				return true;
			}

		} catch (CoreException | IOException e) {
			EsmLogAdapter.INSTANCE.logError("ESM check error", e);
		}
		return false;
	}
	
	@Override
	public void createPartControl(Composite parent) {
		if (partListener == null) {
			partListener = new PreviewPartDTreeListener();
		}
		this.page = new Composite(parent, SWT.NONE);
		page.setLayout(new FillLayout());

		// TODO: Make toolbar			
	}

	
	private HashMap<IWorkbenchPart, ResourceSetListener> resourceListeners = new HashMap<>();
	 
	public void addResourceListener(DTreeEditor editor) {
		IEditorInput input = editor.getEditorInput();				
		Set<Resource> checkedResource = new HashSet<>();
		if (input instanceof SessionEditorInput) {
			SessionEditorInput se = (SessionEditorInput) input;
			EObject o = EsmModelResolver.getEsmModelRoot(se.getSession());
			checkedResource = new HashSet<Resource>(se.getSession().getAllSessionResources());
			if (o != null) {
				checkedResource.add(o.eResource());
			}
		}
		ResourceSetListener resourceSetListener = new FormPreviewOutlineViewResourceSetChansgeListener(EsmPreviewOutlineView.this, checkedResource);
		((TransactionalEditingDomain) editor.getEditingDomain()).addResourceSetListener(resourceSetListener);
		resourceListeners.put(editor, resourceSetListener);
	}
	
	public void addSelectionListener() {
		selectionListener = new FormPreviewOutlineViewDTreeitemSpecSelectionChangeListener(EsmPreviewOutlineView.this);
		getSite().getWorkbenchWindow().getSelectionService().addSelectionListener(selectionListener);
	}

	public void removeResourceLisitener(DTreeEditor editor) {
		if (resourceListeners.containsKey(editor)) {
			ResourceSetListener resourceSetListener = resourceListeners.get(editor);
			((TransactionalEditingDomain) editor.getEditingDomain()).removeResourceSetListener(resourceSetListener);
			resourceListeners.remove(editor);
			
		}
	}
	
	public void removeSelectionLisitener() {
		if (selectionListener != null) {
			getSite().getWorkbenchWindow().getSelectionService().removeSelectionListener(selectionListener);
			selectionListener = null;
			currentItem = null;
		}
	}

	public DTreeItem getSelectedItem(DTreeEditor editor) {
		DTreeItem selected = null;
		ISelection selection = editor.getSite().getSelectionProvider().getSelection();
		if (selection instanceof IStructuredSelection) {			
			IStructuredSelection s = (IStructuredSelection) selection;
			if (s.getFirstElement() != null && s.getFirstElement() instanceof DTreeItem) {
				// System.out.println(part.getClass().toString() + "  " + s.getFirstElement().toString());
				selected = (DTreeItem) s.getFirstElement();
			}
		}
		return selected;
	}
	
	
	/*
	 * (non-Javadoc)
	 * 
	 * @see org.eclipse.ui.part.WorkbenchPart#dispose()
	 */
	@Override		
	public void dispose() {

		removeSelectionLisitener();
		resourceListeners.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)).forEach((k, v) -> {
			removeListenerObject(v);
		});
		
		
		// Remove all resourceListener
		try {
			PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().removePartListener(partListener);
		} catch (NullPointerException e) {
			// part of the workbench is already gone. Ignore it.
		}
		partListener = null;
        browser.dispose();
		super.dispose();
	}

	@Override
	public void setFocus() {
		// TODO Auto-generated method stub

	}


    protected void initPreview(Composite sashForm) {
		this.browser = new BrowserAccess(sashForm);
    	
    	browser.ensureBrowser(new BrowserContentInitializer() {

			@Override
			public void initialize(Browser browser) {
				// TODO Auto-generated method stub	
			}    		
    	});
        setInternalPreview(true);
        
        new BrowserCallbackFunction(
        		(t) -> {
        			browserIsReady = true;
        			//browser.getBrowser().execute(pagePreview.setWidth(width).toString());
        	        
        	        if (currentItem != null) {
        	    		setSelectedItem(currentEditor, currentItem);
        	    	}
        	        return null;
    			}, browser.getBrowser(), "browserIsReady");

    }
    
    @SuppressWarnings({ "unchecked", "rawtypes" })
	public List<DTreeItem> getTreeItems(DTreeEditor editor) {
    	if (editor != null) {
	        if (editor.getEditorInput() instanceof SessionEditorInput) {
	            SessionEditorInput sessionEditorInput = (SessionEditorInput) editor.getEditorInput();
	            DTree root = (DTree) sessionEditorInput.getInput();
	            return new ArrayList(root.getOwnedRepresentationElements());
	        }
    	}
		return Collections.emptyList();
   
    }
    
    
    public void renderTree(DTreeEditor editor) {
    	if (System.currentTimeMillis() - lastRender < 100) {
    		return;
    	}
    	lastRender = System.currentTimeMillis();
    	
    	StringBuilder css = new StringBuilder();
    	StringBuilder html = new StringBuilder();
    	
    	for (DTreeItem item : getTreeItems(editor)) {
        	render(css, item, new CssRenderer());
        	render(html, item, new BodyTagRenderer());
    	}
        browserIsReady = false;
        System.out.println("Render");
    	browser.safeBrowserSetText(pagePreview.content(width, css.toString(), html.toString()).toString());
    	//System.out.println(pagePreview.content(width, css.toString(), html.toString()).toString());
    }
    

    
    private void render(StringBuilder sb, DTreeItem treeItem, VisualElementRenderer renderer) {
    	VisualElementProcessor processor = null;

    	if (treeItem.getTarget() instanceof Container) {
    		processor = new ContainerProcessor((Container) treeItem.getTarget());
    	} else if (treeItem.getTarget() instanceof TransferObjectTable) {
    		processor = new TransferObjectTableProcessor((TransferObjectTable) treeItem.getTarget());
    	}
    	if (processor != null) {
    		processor.process(renderer);
    		sb.append(renderer.toString());
    	}
    }
    
    public void setSelectedItem(DTreeEditor editor, DTreeItem selected) {

    	if (!initialized) {
    		initPreview(page);
    		initialized = true;
    	}
 
    	if (!Objects.equal(currentEditor, editor)) {
    		currentEditor = editor;
           	currentItem = selected;
    		if (editor != null) {
    			renderTree(editor);    			
    		}
    	}
    	if (browserIsReady) {
        	browser.getBrowser().execute(pagePreview.select(selected).toString());
    	}

    }
    
    public void contentChanged() {

    	if (!initialized) {
    		initPreview(page);
    		initialized = true;
    	}

    	if (currentEditor != null) {
    		renderTree(currentEditor);
    	}
    }

    
    public void setInternalPreview(boolean internalPreview) {
        browser.setEnabled(internalPreview);
        // after this the browser will be hidden/shown ...
        // otherwise we got an empty space appearing
        this.page.layout(); 
    }

    
    public void zoomIn() {
    	System.out.println("Zoom in");
    }

    public void zoomOut() {
    	System.out.println("Zoom out");
    }

    public void zoomReset() {
    	System.out.
    	println("Zoom reset");
    }

    public void resizePhone() {
    	// 360
    	width = 411;
    	renderTree(currentEditor);
    }

    public void resizeTablet() {
    	// 768
    	width = 800;
    	renderTree(currentEditor);
    }

    public void resizeScreen() {
    	// 1280
    	width = 1366;
    	renderTree(currentEditor);
    }
}
