import Rulez from "rulez-fork";
import $ from 'jquery';


export function initRuler(width) {

	var rulerHSvg = document.getElementById('svgH');
	var rulerH = new Rulez({
		units: 'px',
		element: rulerHSvg,
		textDefaults: { 
		    offset: 30,
			centerText: false,
		}

	});
	var rulerVSvg = document.getElementById('svgV');
	var rulerV = new Rulez({ 
		units: 'px',
		element: rulerVSvg,
		layout: 'vertical',
		textDefaults: { 
			rotation: 90,
		    offset: 25,
			centerText: false,
		}
	}); 
	$('#svgH').css('width', width);
	$('#svgV').css('height', '100%');
	rulerH.render();	
	rulerV.render();
	var scroll = window;
	scroll.addEventListener('scroll', function () {
		rulerH.scrollTo(scroll.scrollX);
		rulerV.scrollTo(scroll.scrollY);
	});
}