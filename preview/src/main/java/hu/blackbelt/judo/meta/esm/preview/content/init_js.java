package hu.blackbelt.judo.meta.esm.preview.content;

public class init_js {
	public static String content = 
	"$(document).ready(function () {\n" + 
	"    M.AutoInit();\n" + 
	"    MaterialDateTimePicker.create($('.TimestampType'))\n" + 
	"    /* $('.StringType').characterCounter(); */\n" +
	"    $('.DateType').datepicker();\n" +
	"    var horizontalRulerSvg = document.getElementById('horizontalRulerSvg');\n" + 
	"    var horizontalRuler = new Rulez({\n" + 
	"        units: 'px',\n" + 
	"        element: horizontalRulerSvg\n" + 
	"    });\n" + 
	"    horizontalRuler.render();\n" +	
	"    var verticalRulerSvg = document.getElementById('verticalRulerSvg');\n" + 
	"    var verticalRuler = new Rulez({\n" + 
	"        units: 'px',\n" + 
	"        element: verticalRulerSvg,\n" + 
	"    	 layout: 'vertical',\n" + 
	" 		 textDefaults: {\n" + 
	"          rotation: 90\n" + 
	"		 }\n" +
	"    });\n" + 
	"    verticalRuler.render();\n" +	
	"});";
	
}
