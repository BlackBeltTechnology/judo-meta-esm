package hu.blackbelt.judo.meta.esm.preview.content;

import org.apache.commons.lang3.StringEscapeUtils;

public class index_html {

	
	public static String header_start =
	"<!doctype html>\n" + 
	"<html class=\"no-js\" lang=\"\">\n" + 
	"    <head>\n"+ 
	"        <meta charset=\"utf-8\">\n" + 
	"        <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge,chrome=1\">\n" + 
	"        <title></title>\n" + 
	"        <meta name=\"description\" content=\"\">\n" + 
	"        <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n";
	
	public static String default_styles_and_script =
	
	"		 <style>\n" +
				normalize_css.content +
	"		 </style>\n" +
	"		 <style>\n" +
				material_icons_css.content +
	"		 </style>\n" +
	"		 <style>\n" +
				materialize_css.content +
	"		 </style>\n" +
	"		 <style>\n" +
				rulez_css.content +
	"		 </style>\n" +
	"		 <style>\n" +
				main_css.content +
	"		 </style>\n" +
	"		 <script>\n" +
				modernizr_js.content +
	"		 </script>\n" +
	"        <script>\n" + 
				jquery_js.content +
	"		 </script>\n" + 
	"        <script>\n" + 
				materialize_js.content +
	"		 </script>\n" +
	"        <script>\n" + 
				materialize_datetimepicker_js.content +
	"		 </script>\n" +
	"        <script>\n" + 
				rulez_js.content +
	"		 </script>\n";

		
	public static String header_end =	
	"    </head>\n"; 
	
	public static String body_start =				
	"    <body>\n" + 
	"\n" + 
	"		 <div class=\"ruler-horizontal\"><svg id=\"svgH\" xmlns=\"http://www.w3.org/2000/svg\"></svg></div>" +
	"		 <div class=\"ruler-vertical\"><svg id=\"svgV\" xmlns=\"http://www.w3.org/2000/svg\"></svg></div>" +
	"        <div id=\"canvas\" class=\"main-container\">\n" + 
	"            <div class=\"main wrapper clearfix\">\n" + 
	"";
	
	
	public static String body_end =				
	"            </div> <!-- #main -->\n" + 
	"        <script>\n" + 
			init_js.content +
	"		 </script>\n" +
	"        </div> <!-- #main-container -->\n" + 
	"\n" + 

	/*
	"        <script>\n" + 
			 jquery_js.content +
	"		 </script>\n" + 
	"        <script>\n" + 
	 		 materialize_js.content +
	"		 </script>\n" + 
	"        <script>window.jQuery || document.write('<script>" + StringEscapeUtils.escapeEcmaScript(jquery_js.content) + "<\\/script>')</script>\n" + 
	"        <script>\n" + 
	 		 plugins_js.content +
	"		 </script>\n" + 
	"\n" +  */
	"    </body>\n" + 
	"</html>\n" + 
	"";


}
