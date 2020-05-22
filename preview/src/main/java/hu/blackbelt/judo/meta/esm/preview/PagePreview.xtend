package hu.blackbelt.judo.meta.esm.preview

import org.osgi.framework.Bundle
import java.io.InputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import org.eclipse.sirius.tree.DTreeItem
import static extension hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.getId

class PagePreview {
	def content(int width, String css, String html) '''	
		<!DOCTYPE html>
		<html>
		   <head>
		      <title>Judo Preview</title>
		      <meta charset="utf-8">
		      <meta name="viewport" content="width=device-width, initial-scale=1">
	
			  <style>«EsmPreviewPlugin.^default.bundle.css»</style>
			  <style>«css»</style>
			  <style>
			  	.judo-selected-element {
			    	box-shadow: 0 0 0 1px red;
			  	}
			  </style>
		   </head>
		
		   <body class="mdc-typography">
		
				 <div class="ruler-horizontal"><svg id="svgH" xmlns="http://www.w3.org/2000/svg"></svg></div>
				 <div class="ruler-vertical"><svg id="svgV" xmlns="http://www.w3.org/2000/svg"></svg></div>
		      
		      <div id="canvas" class="ruler-container main-content" style="width: «width»px" fixed-width="«width»">
				«html»
		      </div>
		      <script>«EsmPreviewPlugin.^default.bundle.js»</script>
              <script type="text/javascript" src="https://cdnjs.cloudflare.com/ajax/libs/firebug-lite/1.4.0/firebug-lite.js">
              {
		                    saveCookies : true,
		                    startOpened : true,
		                    startInNewWindow : false,
		                    showIconWhenHidden : true,
		                    overrideConsole : true,
		                    ignoreFirebugElements : true,
		                    disableXHRListener : false,
		                    disableWhenFirebugActive :true,
		                    enableTrace : true,
		                    enablePersistent : false
             }
             </script>
		   </body>
		</html>
	'''
	
	def select(DTreeItem selected) {	
		var id = selected?.target.id;
		return '''
			setSelectedId("«id?:"undefinded"»");
		 '''
	}


	def css(Bundle bundle) {
		bundle.getEntry("web-app/dist/bundle.css").openStream.readBytes;
	}

	def js(Bundle bundle) {
		bundle.getEntry("web-app/dist/bundle.js").openStream.readBytes;
	}
	
	def String readBytes(InputStream inputStream) throws IOException {
    	var byte[] b = newByteArrayOfSize(4096)
	    var os = new ByteArrayOutputStream();
    	var int c;
    	while ((c = inputStream.read(b)) != -1) {
        	os.write(b, 0, c);
    	}
    	return new String(os.toByteArray(), "UTF-8");
	}
	
}