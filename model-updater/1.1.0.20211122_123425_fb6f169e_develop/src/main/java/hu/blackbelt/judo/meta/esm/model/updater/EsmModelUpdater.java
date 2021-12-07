package hu.blackbelt.judo.meta.esm.model.updater;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.eclipse.emf.ecore.xmi.impl.BasicResourceHandler;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.type.BinaryType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;

public class EsmModelUpdater {
    
    static EsmModel esmModel;

    public static void main(String[] args) {
        
        if (args.length == 0) {
            System.out.println("Please provide a model to update.");
        } else {
            File model = new File(args[0]);
            if (model.exists() && model.isFile() && model.canRead() && model.canWrite()) {
                try {
                    updateLabeling(model, model.getName());
                    removeFeatures(model);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                
            } else {
                System.out.println("Please provide a valid path.");
            }
        }
        
    }
    
    private static void updateLabeling(File model, String modelName) throws Exception {

            esmModel = EsmModel.loadEsmModel(EsmModel.LoadArguments.esmLoadArgumentsBuilder()
                    .uri(URI.createFileURI(model.getAbsolutePath()))
                    .name(modelName)
                    .build());

            Map<Object, Object> saveOptions = new HashMap<>();
            saveOptions.put(XMLResource.OPTION_DECLARE_XML, Boolean.TRUE);
            saveOptions.put(XMLResource.OPTION_ENCODING, "UTF-8");
            saveOptions.put(XMLResource.OPTION_KEEP_DEFAULT_CONTENT, Boolean.TRUE);
            saveOptions.put(XMLResource.OPTION_RESOURCE_HANDLER, new BasicResourceHandler() {
                @Override
                public void preSave(XMLResource resource, OutputStream outputStream, Map<?, ?> options) {
                    TreeIterator<Notifier> it = resource.getResourceSet().getAllContents();
                    while (it.hasNext()) {
                        Notifier content = it.next();
                        if (content instanceof VisualElement) {
                            VisualElement visualElement = (VisualElement)content;
                            if (!visualElement.isShowLabel() && visualElement.getLabel() != null && visualElement.getLabel().trim().length() > 0) {
                                visualElement.setLabel(null);
                            }
                            if (!visualElement.isShowIcon() && visualElement.getIconName() != null && visualElement.getIconName().trim().length() > 0) {
                                visualElement.setIconName(null);
                            }

                            if (visualElement.isShowLabel() && (visualElement.getLabel() == null || visualElement.getLabel().trim().length() == 0)) {
                                visualElement.setLabel(visualElement.getEffectiveLabel());
                            }
                            if (visualElement.isShowIcon() && (visualElement.getIconName() == null || visualElement.getIconName().trim().length() == 0)) {
                                if (visualElement instanceof DataField) {
                                    setDefaultIcon((DataField) visualElement);
                                }
                                if (visualElement instanceof TabularReferenceField) {
                                    visualElement.setIconName("table_rows");
                                }
                                if (visualElement instanceof OperationForm) {
                                    visualElement.setIconName("chevron_right");
                                }
                            }
                        }
                    }
                }
            });

            esmModel.saveEsmModel(EsmModel.SaveArguments.esmSaveArgumentsBuilder().saveOptions(saveOptions).file(model));
    }
    
    private static void removeFeatures(File model) throws IOException {
        String data = FileUtils.readFileToString(model, StandardCharsets.UTF_8);
        data = data.replaceAll("\\s(showIcon|showLabel)\\=\"(true|false)\"", "");
        FileUtils.writeStringToFile(model, data, StandardCharsets.UTF_8);
    }

    private static DataField setDefaultIcon(DataField self) {
        if (self.getDataFeature().getMember().getDataType() instanceof StringType) {
            self.setIconName("text_fields");
        } else if (self.getDataFeature().getMember().getDataType() instanceof NumericType) {
            self.setIconName("dialpad");
        } else if (self.getDataFeature().getMember().getDataType() instanceof TimestampType) {
            self.setIconName("schedule");
        } else if (self.getDataFeature().getMember().getDataType() instanceof DateType) {
            self.setIconName("calendar_today");
        } else if (self.getDataFeature().getMember().getDataType() instanceof PasswordType) {
            self.setIconName("vpn_key");
        } else if (self.getDataFeature().getMember().getDataType() instanceof BooleanType) {
            self.setIconName("check_box");
        } else if (self.getDataFeature().getMember().getDataType() instanceof EnumerationType) {
            self.setIconName("list");
        } else if (self.getDataFeature().getMember().getDataType() instanceof BinaryType) {
            self.setIconName("file-document-outline");
        }
        return self;
    }

}
