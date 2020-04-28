package hu.blackbelt.judo.meta.esm.preview;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.transaction.ResourceSetListener;
import org.eclipse.emf.transaction.ResourceSetListenerImpl;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.sirius.tree.DTreeItem;
import org.eclipse.sirius.tree.business.internal.metamodel.spec.DTreeItemSpec;
import org.eclipse.sirius.tree.business.internal.metamodel.spec.DTreeSpec;
import org.eclipse.sirius.tree.ui.tools.internal.editor.DTreeEditor;
import org.eclipse.sirius.ui.business.api.session.SessionEditorInput;
import org.eclipse.sirius.viewpoint.DRepresentationElement;
import org.eclipse.swt.SWT;
import org.eclipse.swt.browser.Browser;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.ui.IActionBars;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IPartListener;
import org.eclipse.ui.ISelectionListener;
import org.eclipse.ui.IViewPart;
import org.eclipse.ui.IViewSite;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.part.ViewPart;

import hu.blackbelt.judo.meta.esm.preview.BrowserAccess.BrowserContentInitializer;
import hu.blackbelt.judo.meta.esm.preview.content.index_html;
import hu.blackbelt.judo.meta.esm.preview.content.materialize_css;
import hu.blackbelt.judo.meta.esm.preview.html.BodyTagTraverseProcessor;
import hu.blackbelt.judo.meta.esm.preview.html.CssTraverseProcessor;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlTraverseProcessor;
import hu.blackbelt.judo.meta.esm.ui.Container;


public class EsmPreviewOutlineView extends ViewPart {

	private class PreviewPartDTreeListener implements IPartListener {

		@Override
		public void partOpened(IWorkbenchPart part) {
			if (part instanceof DTreeEditor) {
				DTreeEditor dTreeEditor = (DTreeEditor) part;
				// System.out.println("Open DTree: " + part.getTitle() + " " + part.getTitle());				
				try {
					EsmModelResolver esmModelResolver = new EsmModelResolver(dTreeEditor);
					if (esmModelResolver.getEsmModel() != null) {
						PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().showView(EsmPreviewOutlineView.VIEW_ID);
					}
				} catch (CoreException | IOException e) {
					EsmLogAdapter.INSTANCE.logError("Could not set view", e);
				}		

			}
		}

		@Override
		public void partDeactivated(IWorkbenchPart part) {
			System.out.println("Deactivate part: " + part.getTitle());
			if (part instanceof DTreeEditor) {
				DTreeEditor dTreeEditor = (DTreeEditor) part;
				// System.out.println("Close DTree: " + part.getTitle() + " " + part.getTitle());
				if (selectionListener != null) {
					getSite().getWorkbenchWindow().getSelectionService().removeSelectionListener(selectionListener);
					selectionListener = null;
				}
			}
		}

		@Override
		public void partClosed(IWorkbenchPart part) {
			if (part instanceof DTreeEditor) {
				DTreeEditor dTreeEditor = (DTreeEditor) part;
				// System.out.println("Close DTree: " + part.getTitle() + " " + part.getTitle());
				setSelectedItem(null, null);
				if (selectionListener != null) {
					getSite().getWorkbenchWindow().getSelectionService().removeSelectionListener(selectionListener);
					selectionListener = null;
				}
				if (resourceSetListener != null) {
					((DTreeEditor) part).getEditingDomain().removeResourceSetListener(resourceSetListener);
					resourceSetListener = null;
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
			DTreeItemSpec selected = null;
			if (part instanceof DTreeEditor) {
				DTreeEditor dTreeEditor = (DTreeEditor) part;
				ISelection selection = dTreeEditor.getSite().getSelectionProvider().getSelection();
				if (selection instanceof IStructuredSelection) {			
					IStructuredSelection s = (IStructuredSelection) selection;
					if (s.getFirstElement() != null && s.getFirstElement() instanceof DTreeItemSpec) {
						// System.out.println(part.getClass().toString() + "  " + s.getFirstElement().toString());
						selected = (DTreeItemSpec) s.getFirstElement();
					}
				}
				if (resourceSetListener != null) {
					((DTreeEditor) part).getEditingDomain().removeResourceSetListener(resourceSetListener);
					resourceSetListener = null;
				}
				IEditorInput input = ((DTreeEditor) part).getEditorInput();
				
				Set<Resource> checkedResource = new HashSet<>();
				if (input instanceof SessionEditorInput) {
					SessionEditorInput se = (SessionEditorInput) input;
					EObject o = EsmModelResolver.getEsmModelRoot(se.getSession());
					checkedResource = new HashSet(se.getSession().getAllSessionResources());
					if (o != null) {
						checkedResource.add(o.eResource());
					}
				}
				resourceSetListener = new FormPreviewOutlineViewResourceSetChansgeListener(EsmPreviewOutlineView.this, checkedResource);		
				selectionListener = new FormPreviewOutlineViewDTreeitemSpecSelectionChangeListener(EsmPreviewOutlineView.this);

				getSite().getWorkbenchWindow().getSelectionService().addSelectionListener(selectionListener);
				((DTreeEditor) part).getEditingDomain().addResourceSetListener(resourceSetListener);

				setSelectedItem(dTreeEditor, selected);				
			}
		}
	}

	public static final String VIEW_ID = "hu.blackbelt.judo.meta.esm.preview.outline";
	private IPartListener partListener;
	private Composite page;
	private BrowserAccess browser;
	ISelectionListener selectionListener;
	ResourceSetListener resourceSetListener;

	private boolean initialized = false;
	
	private DTreeEditor currentEditor;
	private DTreeItemSpec currentItem;
	

	public EsmPreviewOutlineView() {
		this.partListener = new PreviewPartDTreeListener();
		PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().addPartListener(partListener);
	}

	@Override
	public void init(IViewSite site) throws PartInitException {
		super.init(site);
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

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.eclipse.ui.part.WorkbenchPart#dispose()
	 */
	@Override
	public void dispose() {
		if (selectionListener != null) {
			getSite().getWorkbenchWindow().getSelectionService().removeSelectionListener(selectionListener);
			selectionListener = null;
		}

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

    }
    
    
    public void renderTree(DTreeEditor editor) {
    	
    	if (editor == null) {
    		return;
    	}

        if (editor.getEditorInput() instanceof SessionEditorInput) {
            SessionEditorInput sessionEditorInput = (SessionEditorInput) editor.getEditorInput();
            DTreeSpec root = (DTreeSpec) sessionEditorInput.getInput();
            IStatus status = sessionEditorInput.getStatus();
            
                        	                         
            StringBuffer sb = new StringBuffer();
            sb.append(index_html.header_start);
            sb.append(index_html.default_styles_and_script);

            sb.append("		 <style>\n");
            for (DRepresentationElement item : root.getOwnedRepresentationElements()) {
            	DTreeItem treeItem = (DTreeItem) item;
            	HtmlTraverseProcessor cssHtmlTraverseProcessor = new CssTraverseProcessor();
            	new ContainerTraverser((Container) treeItem.getTarget()).traverse(cssHtmlTraverseProcessor);
            	sb.append(cssHtmlTraverseProcessor.toString());
            }
    		sb.append("		 </style>\n");

            sb.append(index_html.header_end);
                            
            sb.append(index_html.body_start);

            for (DRepresentationElement item : root.getOwnedRepresentationElements()) {
            	DTreeItem treeItem = (DTreeItem) item;
            	HtmlTraverseProcessor htmlTraverseProcessor = new BodyTagTraverseProcessor();
            	new ContainerTraverser((Container) treeItem.getTarget()).traverse(htmlTraverseProcessor);
            	sb.append(htmlTraverseProcessor.toString());
            }
            
            sb.append(index_html.body_end);
            
            // System.out.println(sb.toString());
                            
            browser.safeBrowserSetText(sb.toString());
    	}
    }
    
    public void setSelectedItem(DTreeEditor editor, DTreeItemSpec selected) {

    	if (!initialized) {
    		initPreview(page);
    		initialized = true;
    	}
    	
    	if (editor == null) {
    		return;
    	}

    	boolean editorChanged = true;
    	if (currentEditor != null && currentEditor.equals(editor)) {
    		editorChanged = false;
    	}
    	if (editorChanged) {
    		renderTree(editor);
    		currentEditor = editor;
    	}
    	
    	browser.safeBrowserEvaluateJavascript("if ($('.selected-element').length) { $('.selected-element').removeClass('selected-element'); }");
    	if (selected != null) {
    		String id = HtmlTraverseProcessor.getId(selected.getTarget());
        	browser.safeBrowserEvaluateJavascript("$('#" + id + "').addClass('selected-element');");   
        	browser.safeBrowserEvaluateJavascript("$([document.documentElement, document.body]).animate({\n" + 
        			"        scrollTop: $(\"#" + id + "\").offset().top\n" + 
        			"    }, 500);");
        	
    	}
    }
    
    public void contentChanged() {

    	if (!initialized) {
    		initPreview(page);
    		initialized = true;
    	}

    	boolean contentChanged = true;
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


}
