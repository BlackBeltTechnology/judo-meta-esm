package hu.blackbelt.judo.meta.esm.preview.content;

public class materialize_datetimepicker_js {

	public static String content = 
	"/*!\n" + 
	" * Fawad Tariq (http://github.com/fawadtariq)\n" + 
	" * Materialize Date Time Picker v0.1.1-beta\n" + 
	" * Based on Materialize (http://materializecss.com)\n" + 
	" */\n" + 
	"var MaterialDateTimePicker = {\n" + 
	"    control: null,\n" + 
	"    dateRange: null,\n" + 
	"    pickerOptions: null,\n" + 
	"    create: function(element){\n" + 
	"        this.control = element == undefined? $('#' + localStorage.getItem('element')) : element;\n" + 
	"        element = this.control;\n" + 
	"        if (this.control.is(\"input[type='text']\"))\n" + 
	"        {\n" + 
	"            var defaultDate = new Date();\n" + 
	"            element.off('click');\n" + 
	"            element.datepicker({\n" + 
	"                format:  'yyyy/mm/dd',\n" + 
	"                selectMonths: true,\n" + 
	"                dismissable: false,\n" + 
	"                autoClose: true,\n" + 
	"                onClose: function(){\n" + 
	"                    element.datepicker('destroy');\n" + 
	"                    element.timepicker({\n" + 
	"                        dismissable: false,\n" + 
	"                        onSelect: function(hr, min){\n" + 
	"                            element.attr('selectedTime', (hr + \":\" + min).toString());\n" + 
	"                        },\n" + 
	"                        onCloseEnd: function(){\n" + 
	"                           element.blur();\n" + 
	"                       }\n" + 
	"                    });\n" + 
	"                    $('button.btn-flat.timepicker-close.waves-effect')[0].remove();\n" + 
	"                    \n" + 
	"                    if(element.val() != \"\")\n" + 
	"                    {\n" + 
	"                        element.attr('selectedDate', element.val().toString());\n" + 
	"                    }\n" + 
	"                    else\n" + 
	"                    {\n" + 
	"                        element.val(defaultDate.getFullYear().toString() + \"/\" + (defaultDate.getMonth() + 1).toString() + \"/\" + defaultDate.getDate().toString())\n" + 
	"                        element.attr('selectedDate', element.val().toString());\n" + 
	"                    }\n" + 
	"                    element.timepicker('open');\n" + 
	"                }\n" + 
	"            });\n" + 
	"            element.unbind('change');\n" + 
	"            element.off('change');\n" + 
	"            element.on('change', function(){\n" + 
	"                if(element.val().indexOf(':') > -1){\n" + 
	"                    element.attr('selectedTime', element.val().toString());\n" + 
	"                    element.val(element.attr('selectedDate') + \" \" + element.attr('selectedTime'));\n" + 
	"                    element.timepicker('destroy');\n" + 
	"                    element.unbind('click');\n" + 
	"                    element.off('click');\n" + 
	"                    element.on('click', function(e){\n" + 
	"                        element.val(\"\");\n" + 
	"                        element.removeAttr(\"selectedDate\");\n" + 
	"                        element.removeAttr(\"selectedTime\");\n" + 
	"                        localStorage.setItem('element', element.attr('id'));\n" + 
	"                        MaterialDateTimePicker.create.call(element);\n" + 
	"                        element.trigger('click');\n" + 
	"                    });\n" + 
	"                }\n" + 
	"            });\n" + 
	"            $('button.btn-flat.datepicker-cancel.waves-effect, button.btn-flat.datepicker-done.waves-effect').remove();\n" + 
	"            this.addCSSRules();\n" + 
	"            return element;\n" + 
	"        }\n" + 
	"        else\n" + 
	"        {\n" + 
	"            console.error(\"The HTML Control provided is not a valid Input Text type.\")\n" + 
	"        }\n" + 
	"    },\n" + 
	"    addCSSRules: function(){\n" + 
	"        $('html > head').append($('<style>div.modal-overlay { pointer-events:none; }</style>'));\n" + 
	"    },\n" + 
	"}";
}
