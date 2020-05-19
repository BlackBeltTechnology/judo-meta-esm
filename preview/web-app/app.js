import {
  MDCCheckbox,
  MDCChipSet,
  MDCDialog,
  MDCDrawer,
  MDCFormField,
  MDCIconButtonToggle,
  MDCLinearProgress,
  MDCList,
  MDCMenu,
  MDCRadio,
  MDCRipple,
  MDCSelect,
  MDCSlider,
  MDCSnackbar,
  MDCSwitch,
  MDCTabBar,
  MDCTextField,
  MDCTextFieldHelperText,
  MDCTopAppBar,
  MDCDataTable
} from './components';

// Import my theme variables
import themeName from './judo-theme';
import {initRuler} from './ruler';
import $ from 'jquery';

window.setSelectedId = function(id) {
	console.log("Selected: " + id);
	if ($(".judo-selected-element").length) {
		$(".judo-selected-element").removeClass("judo-selected-element");
	};

	if ($("#" + id).length) { 
		$("#" + id).addClass("judo-selected-element");
		$([document.documentElement, document.body]).animate({scrollTop: $("#" + id).offset().top - 50}, 0);
	}
}

window.initMDC = function() {
	//
	// Instantiate all components in the main content
	//

	const mainEl = document.querySelector('.main-content');


	// Button
	const buttonEls = Array.from(mainEl.querySelectorAll('.mdc-button'));
	buttonEls.forEach((el) => new MDCRipple(el));

	/*
	// Icon button toggle
	const iconToggleEl = mainEl.querySelector('#icon-toggle-button');
	const iconToggle = new MDCIconButtonToggle(iconToggleEl);
	iconToggle.unbounded = true;
	*/


	// Card
	const cardPrimaryActionEls = Array.from(mainEl.querySelectorAll('.mdc-card__primary-action'));
	cardPrimaryActionEls.forEach((el) => new MDCRipple(el));

	// Chips
	const chipSetEls = Array.from(mainEl.querySelectorAll('.mdc-chip-set'));
	chipSetEls.forEach((el) => new MDCChipSet(el));

	// Text field
	const textFieldEls = Array.from(mainEl.querySelectorAll('.mdc-text-field'));
	textFieldEls.forEach((el) => {
	  let textField = new MDCTextField(el);
	  if (el.classList.contains('text-field-with-input')) {
		textField.value = 'Input text';
	  }
	});
	const helperTextEls = Array.from(mainEl.querySelectorAll('.mdc-text-field-helper-text'));
	helperTextEls.forEach((el) => new MDCTextFieldHelperText(el));

	/*
	// Linear progress
	const linearProgressEl = mainEl.querySelector('.mdc-linear-progress');
	const linearProgress = new MDCLinearProgress(linearProgressEl);
	linearProgress.progress = 0.5;
	*/


	// FAB
	const fabEls = Array.from(mainEl.querySelectorAll('.mdc-fab'));
	fabEls.forEach((el) => new MDCRipple(el));

	// Checkbox
	const checkboxEls = Array.from(mainEl.querySelectorAll('.mdc-checkbox'));
	checkboxEls.forEach((el) => {
	  let checkbox = new MDCCheckbox(el);
	  if (el.classList.contains('indeterminate-checkbox')) {
		checkbox.indeterminate = true;
	  }
	});


	// Radio
	const radioEls = Array.from(mainEl.querySelectorAll('.mdc-radio'));
	radioEls.forEach((el) => new MDCRadio(el));

	// Switch
	const switchEls = Array.from(mainEl.querySelectorAll('.mdc-switch'));
	switchEls.forEach((el) => new MDCSwitch(el));

	// Top app bar
	const topAppBarEls = Array.from(mainEl.querySelectorAll('.mdc-top-app-bar'));
	topAppBarEls.forEach((el) => new MDCTopAppBar(el));

	// List
	const listEls = Array.from(mainEl.querySelectorAll('.mdc-list'));
	listEls.forEach((el) => {
	  let list = new MDCList(el);
	  list.listElements.map((listItemEl) => new MDCRipple(listItemEl));
	  list.singleSelection = true;
	});


	// Select
	const selectEls = Array.from(mainEl.querySelectorAll('.mdc-select'));
	selectEls.forEach((el) => new MDCSelect(el));

	/*
	// Snackbar
	const snackbarEl = mainEl.querySelector('.mdc-snackbar');
	new MDCSnackbar(snackbarEl);

	// Dialog
	const dialogEl = mainEl.querySelector('.mdc-dialog');
	new MDCDialog(dialogEl);

	// Slider
	const sliderEl = mainEl.querySelector('.mdc-slider');
	const slider = new MDCSlider(sliderEl);
	slider.value = 5;
	*/
	// Menu
	//const menuEl = mainEl.querySelector('.mdc-menu');
	//const menu = new MDCMenu(menuEl);

	/*
	menu.open = true;
	// Override MDCMenuSurfaceFoundation so the menu never closes
	menu.menuSurface_.foundation_.close = () => {};
	// Focus first component when menu is done opening if not in an iframe
	if (window.top === window) {
	  menuEl.addEventListener('MDCMenuSurface:opened', () => document.querySelector('.mdc-button').focus());
	} */

	/*
	// Tabs
	const tabBarEl = mainEl.querySelector('.mdc-tab-bar');
	new MDCTabBar(tabBarEl);
	*/

	// Data Table
	//const dataTableEl = document.querySelector('.mdc-data-table');
	//new MDCDataTable(dataTableEl);

	// Tab bar control
	console.log("Activate tab handler");
	[].forEach.call(mainEl.querySelectorAll('.mdc-tab-bar'), function(tabBarTag) {
	  var tabBar = new MDCTabBar(tabBarTag);
	  var contentEls = tabBarTag.querySelectorAll('.judo-tab');
	  tabBar.listen('MDCTabBar:activated', function(event) {
		console.log("Tab activated: " + event.detail.index);
		tabBarTag.querySelector('.judo-tab--active').classList.remove('judo-tab--active');
		// Show content for newly-activated tab
		contentEls[event.detail.index].classList.add('judo-tab--active');
	  });
	});
	
	console.log("Init finished.");

}

$(document).ready(function() {
	if ($("#canvas").attr("fixed-width")) {
//		document.querySelector(":root").style.setProperty("--canvas-width", ($("#canvas").width() - 50.0) + "px")
		document.querySelector(":root").style.setProperty("--canvas-width", ($("#canvas").attr("fixed-width") - 50) + "px")		
	} else {
		$("#canvas").width(($(window).width() - 50.0))
		document.querySelector(":root").style.setProperty("--canvas-width",  ($(window).width() - 50.0) + "px")		

		$(window).on('resize', function(){
			$("#canvas").width(($(window).width() - 50.0))
			document.querySelector(":root").style.setProperty("--canvas-width",  ($(window).width() - 50.0) + "px")
			initRuler($("#canvas").width());
		});

	}
	initRuler($("#canvas").width());
	initMDC();
	if (typeof browserIsReady === "function") { 
		browserIsReady();		
	}
});




