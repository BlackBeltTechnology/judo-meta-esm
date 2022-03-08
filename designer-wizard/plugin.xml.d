<?xml version="1.0" encoding="UTF-8"?>
<?eclipse version="3.4"?>
<plugin>

   <extension point="org.eclipse.ui.startup">
    	<startup class="hu.blackbelt.judo.meta.esm.designer.wizard.PomXmlTatamiVersionUpdate"/>
   </extension>
  
   <extension
         point="org.eclipse.ui.newWizards">
      <category
			id="org.eclipse.ui.Basic"
            name="Judo">
      </category>
      <!--<wizard
            category="hu.blackbelt.judo.meta.esm.designer.wizard.judoCategory"
            class="hu.blackbelt.judo.meta.esm.designer.wizard.EsmModelWizard"
            icon="icon/judo-icon32.png"
            id="hu.blackbelt.judo.meta.esm.designer.wizard.judowizard"
            name="New Judo Project">
      </wizard>-->
      <wizard
            category="hu.blackbelt.judo.meta.esm.designer.wizard.judoCategory"
            class="hu.blackbelt.judo.meta.esm.designer.wizard.EsmModelWizardForToolbar"
            icon="icon/icons8-new-copy-16.png"
            id="hu.blackbelt.judo.meta.esm.designer.wizard.judowizardfortoolbar"
            project="true"
            name="New Judo Project">
            <description>
                Create new Judo Project
            </description>
      </wizard>
   </extension>

<!--
<extension point="org.eclipse.ui.menus">
   <menuContribution
         allPopups="false"
         locationURI="menu:org.eclipse.ui.main.toolbar">
      <toolbar id="id.of..toolbar">
         <command commandId="org.eclipse.ui.newWizard">
            <parameter name="newWizardId" value="hu.blackbelt.judo.meta.esm.designer.wizard.judowizard" />
         </command>
      </toolbar>
   </menuContribution>
</extension>
-->

	<extension
		id="toolbar:org.eclipse.ui.workbench.file?after=newWizardDropDown"
		point="org.eclipse.ui.menus">
		<menuContribution
			locationURI="toolbar:org.eclipse.ui.workbench.file">
			<command
				commandId="org.eclipse.ui.newWizard">
				<parameter name="newWizardId" value="hu.blackbelt.judo.meta.esm.designer.wizard.judowizardfortoolbar" >
				</parameter>
			</command>
		</menuContribution>

		<menuContribution locationURI="menu:file">
					<command
						commandId="org.eclipse.ui.newWizard">
						<parameter name="newWizardId" value="hu.blackbelt.judo.meta.esm.designer.wizard.judowizard" >
						</parameter>
					</command>
		</menuContribution>

	</extension>

    <!--
    <extension point="org.eclipse.ui.menus">
       <menuContribution
             allPopups="false"
             locationURI="menu:org.eclipse.ui.main.toolbar">
          <toolbar id="id.of..toolbar">
             <command commandId="org.eclipse.ui.newWizard">
                <parameter name="newWizardId" value="hu.blackbelt.judo.meta.esm.designer.wizard.judowizard" />
             </command>
          </toolbar>
       </menuContribution>
    </extension>
    -->


<!--
	<extension
		id="toolbar:org.eclipse.ui.workbench.file?after=newWizardDropDown"
		point="org.eclipse.ui.menus">

		<menuContribution locationURI="menu:file">
					<command
						commandId="org.eclipse.ui.newWizard">
						<parameter name="newWizardId" value="hu.blackbelt.judo.meta.esm.designer.wizard.judowizard" >
						</parameter>
					</command>
		</menuContribution>
		<menuContribution
            locationURI="toolbar:org.eclipse.ui.main.toolbar">
        	 <toolbar
            		   id="customplugin.toolbar">

					<command
						commandId="org.eclipse.ui.newWizard">
						<parameter name="newWizardId" value="hu.blackbelt.judo.meta.esm.designer.wizard.judowizard" >
						</parameter>
					</command>
			</toolbar>
		</menuContribution>
	</extension>
-->

</plugin>
