package hu.blackbelt.judo.meta.esm.designer;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.util.EContentAdapter;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.emf.transaction.util.TransactionUtil;

import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;

class JudoDesignerResourceAdapter extends EContentAdapter {
    @Override
    public void notifyChanged(final Notification notification) {
        super.notifyChanged(notification);

        final EObject notificationObject;

        // The notification instance
        if (notification.getNotifier() instanceof EObject) {
            notificationObject = (EObject)notification.getNotifier();

            if (notificationObject.eResource() == null) {
                return;
            }

            if (!notificationObject.eResource().isLoaded()) {
                return;
            }
        } else {
            return;
        }


        if (notification.getFeature() instanceof EReference) {
            final EReference notificationReference  = (EReference) notification.getFeature();

            TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(notificationObject);
            domain.getCommandStack().execute(new RecordingCommand(domain) {

                @Override
                protected void doExecute() {
                    if (notificationObject instanceof RelationFeature) {
                        RelationFeature relation = (RelationFeature) notificationObject;
                        if (notificationReference.getName().equals("target")) {
                            if (notification.getEventType() == Notification.SET) {
                                Services.purifyRelation(relation);

                                if (relation instanceof TwoWayRelationMember) {
                                    TwoWayRelationMember twRelation = (TwoWayRelationMember) relation;
                                    if (twRelation.getTarget() != null) {
            							twRelation.getTarget().getRelations().add(twRelation.getPartner());
            						}
                                }
                            }
                        }
                    }

                    if (notificationObject instanceof TransferObjectType) {
                        if (notificationReference.getName().equals("relations")) {
                            if (notification.getEventType() == Notification.ADD) {
                                if (notification.getNewValue() instanceof RelationFeature) {
                                    Services.purifyRelation((RelationFeature) notification.getNewValue());
                                }
                            }
                        }
                    }
                }
            });
        } else if (notification.getFeature() instanceof EAttribute) {
            final EAttribute notificationAttribute = (EAttribute) notification.getFeature();

            TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(notificationObject);
            domain.getCommandStack().execute(new RecordingCommand(domain) {

                @Override
                protected void doExecute() {

		            if (notificationObject instanceof TransferObjectType) {
		            	TransferObjectType transfer = (TransferObjectType) notificationObject;
		                if (notificationAttribute.getName().equals("name")) {		                	
		                	Services.updateRepresentations(transfer);
		                }
		            }
                }
            });
        } else {
            return;
        }
    }
}