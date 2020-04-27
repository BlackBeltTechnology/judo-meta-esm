package hu.blackbelt.judo.meta.esm.preview.content;

public class init_js {
	public static String content = 
	"$(document).ready(function () {\n" + 
	"    M.AutoInit();\n" + 
	"    MaterialDateTimePicker.create($('.TimestampType'))\n" + 
	"    $('.StringType').characterCounter();\n" +
	"    $('.DateType').datepicker();\n" +
	"    var horizontalRulerSvg = document.getElementById('horizontalRulerSvg');\n" + 
	"    var rulez = new Rulez({\n" + 
	"        units: 'px',\n" + 
	"        element: horizontalRulerSvg\n" + 
	"    });\n" + 
	"    rulez.render();\n" +	
	"});";
	
}
