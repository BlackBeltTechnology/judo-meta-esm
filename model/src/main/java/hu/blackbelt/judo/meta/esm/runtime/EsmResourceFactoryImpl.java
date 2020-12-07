package hu.blackbelt.judo.meta.esm.runtime;

import org.eclipse.emf.common.util.URI;

import org.eclipse.emf.ecore.resource.Resource;

import org.eclipse.emf.ecore.resource.impl.ResourceFactoryImpl;

public class EsmResourceFactoryImpl extends ResourceFactoryImpl {
	public EsmResourceFactoryImpl() {
		super();
	}

	@Override
	public Resource createResource(URI uri) {
		Resource result = new EsmResourceImpl(uri);
		return result;
	}

}