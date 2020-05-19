package hu.blackbelt.judo.meta.esm.preview.html.renderers.old;

import java.util.function.Function;

import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer;
import hu.blackbelt.judo.meta.esm.preview.html.HtmlRenderer.TagRenderer;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectTable;

public class TransferObjectTableHtmlTag extends TagRenderer<TransferObjectTable> {

	// 	public <T> TagRenderer resolveRedererForClass(Class<T> clazz) {

	public TransferObjectTableHtmlTag(final Function<Class<?>, TagRenderer> resolver) {
		super(
				(t) -> { StringBuilder sb = new StringBuilder();
				/*
					sb.append("<div class=\"TransferObjectTable\" id=\"" + HtmlRenderer.getId(t.getElement()) + "\">");
					sb.append("\n" + 
							"<table class=\"TransferObjectTable__table highlight responsive-table\" id=\"" + HtmlRenderer.getId(t.getElement()) + "__table\">" + 
							"<thead class=\"TransferObjectTable__thead\"  id=\"" + HtmlRenderer.getId(t.getElement()) + "__thead\">" + 
							"<tr class=\"TransferObjectTable__thead__tr\" id=\"" + HtmlRenderer.getId(t.getElement()) + "__thead__tr\">");
					for (Column col : t.getElement().getColumns()) {
						sb.append("<th class=\"TransferObjectTable__th highlight responsive-table\" id=\"" + HtmlRenderer.getId(col) + "__th\">" + col.getLabel() + "</th>");
					}
					sb.append("</tr></thead><tbody class=\"TransferObjectTable__tbody\"  id=\"" + HtmlRenderer.getId(t.getElement()) + "__tbody\">");
					for (int i = 0; i < t.getElement().getMaxVisibleElements(); i++) {
						sb.append("<tr class=\"TransferObjectTable__tbody__tr\" id=\"" + HtmlRenderer.getId(t.getElement()) + "__tbody__tr\">");
						for (Column col : t.getElement().getColumns()) {
							sb.append("<td class=\"TransferObjectTable__tbody__td\" id=\"" + HtmlRenderer.getId(col) + "__tbody__td\">" + col.getLabel() + " - " + i + "</td>");
						}							
						sb.append("</tr>");
					}						
					sb.append("</tbody></table>"); */
					return sb.toString();
					}, 
				(t) -> "</div>");
	}

}
