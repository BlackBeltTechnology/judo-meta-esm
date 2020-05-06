package hu.blackbelt.judo.meta.esm.preview;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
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
import org.eclipse.sirius.diagram.business.internal.sync.VisualIDMap;
import org.eclipse.sirius.tree.DTreeItem;
import org.eclipse.sirius.tree.business.internal.metamodel.spec.DTreeItemSpec;
import org.eclipse.sirius.tree.business.internal.metamodel.spec.DTreeSpec;
import org.eclipse.sirius.tree.ui.tools.internal.editor.DTreeEditor;
import org.eclipse.sirius.ui.business.api.session.SessionEditorInput;
import org.eclipse.sirius.viewpoint.DRepresentationElement;
import org.eclipse.swt.SWT;
import org.eclipse.swt.browser.Browser;
import org.eclipse.swt.browser.BrowserFunction;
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
import hu.blackbelt.judo.meta.esm.preview.html.BodyTagRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.CssRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRendererParams;
import hu.blackbelt.judo.meta.esm.preview.processors.ContainerProcessor;
import hu.blackbelt.judo.meta.esm.preview.processors.TransferObjectTableProcessor;
import hu.blackbelt.judo.meta.esm.preview.processors.VisualElementProcessor;
import hu.blackbelt.judo.meta.esm.preview.processors.VisualElementRenderer;
import hu.blackbelt.judo.meta.esm.type.DataType;
import hu.blackbelt.judo.meta.esm.ui.Container;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;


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
	private boolean browserIsReady = false;
	
	private int width = 1280 + 50;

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
        
        new BrowserIsReady(browser.getBrowser(), "browserIsReady");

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
            	render(sb, (DTreeItem) item, new CssRenderer());
            }
    		sb.append("		 </style>\n");

            sb.append(index_html.header_end);
                            
            sb.append(index_html.body_start);

            for (DRepresentationElement item : root.getOwnedRepresentationElements()) {
            	render(sb, (DTreeItem) item, new BodyTagRenderer());
            }
            
            sb.append(index_html.body_end);
            
            // System.out.println(sb.toString());
                            
            
            browserIsReady = false;
            browser.safeBrowserSetText(sb.toString());
            
        	
          
            if (editor != null && currentItem != null) {
            	setSelectedItem(editor, currentItem);
            }
            // Object o = browser.safeBrowserEvaluateJavascript("$(document).scrollTop()");
            // System.out.println(o);

        }
    }
    
    private void render(StringBuffer sb, DTreeItem treeItem, VisualElementRenderer renderer) {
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
    
    public class BrowserIsReady extends BrowserFunction {

    	Browser browser = null;
    	String functionName = null;
    	
		public BrowserIsReady(Browser browser, String name) {
			super(browser, name);
		
			this.browser = browser;
			this.functionName = name;
		}
    	

		public Object function (Object[] args) {
			browserIsReady = true;
			
            browser.execute(
            		//"$('body').css('width', '1400px');\n" +
            		"M.AutoInit();\n" + 
    				"MaterialDateTimePicker.create($('.TimestampType'))\n" + 
    				"/* $('.StringType').characterCounter(); */\n" +
    				"$('.DateType').datepicker();\n" +
    				"$('.tabs').tabs();" +
					"var rulerHSvg = document.getElementById('svgH');\n" + 
    				"var rulerH = new Rulez({\n" + 
    				"    units: 'px',\n" + 
    				"    element: rulerHSvg\n" + 
    				"});\n" + 
    				"var rulerVSvg = document.getElementById('svgV');\n" + 
    				"var rulerV = new Rulez({\n" + 
    				"    units: 'px',\n" + 
    				"    element: rulerVSvg,\n" + 
    				"	 layout: 'vertical',\n" + 
    				"    textDefaults: {\n" + 
    				"      rotation: 90\n" + 
    				"	 }\n" +
    				"});\n" +             
            		"$('#svgH').css('width', '" + width + "');\n" +
            		"$('#svgV').css('height', '100%');\n" +
            		"$('#canvas').css('width', '" +  width + "');\n" +
            		"rulerH.render();\n" +	
                	"rulerV.render();\n" +
            		"var scroll = window;\n" + 
            		"scroll.addEventListener('scroll', function () {\n" + 
            		"  rulerH.scrollTo(scroll.scrollX);\n" + 
            		"  rulerV.scrollTo(scroll.scrollY);\n" + 
            		"});\n" + 
            		"");
            
            if (currentItem != null) {
	    		setSelectedItem(currentEditor, currentItem);
	    	}
	    	return null;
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
    		currentEditor = editor;
			renderTree(editor);
    	}

    	if (browserIsReady) {
	    	browser.safeBrowserExecuteJavascript("if ($('.selected-element').length) { $('.selected-element').removeClass('selected-element'); }");
	    	if (selected != null) {
	    		String id = HtmlRenderer.getId(selected.getTarget());
	        	browser.safeBrowserExecuteJavascript("$('#" + id + "').addClass('selected-element');");   
	        	browser.safeBrowserExecuteJavascript("if ($(\"#" + id + "\").length) { $([document.documentElement, document.body]).animate({\n" + 
	        			"        scrollTop: $(\"#" + id + "\").offset().top - 50\n" + 
	        			"    }, 0); }");
	        	
	    	}
    	}
    	currentItem = selected;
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

    
    public void zoomIn() {
    	System.out.println("Zoom in");
    }

    public void zoomOut() {
    	System.out.println("Zoom out");
    }

    public void zoomReset() {
    	System.out.println("Zoom reset");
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
