package com.rescue.modules.document.template;

import com.rescue.core.singleton.AppConfig;

import java.time.LocalDate;

// TEMPLATE METHOD pattern - the parent of every document the rescue prints
// (donation receipt, tax document, volunteer certificate).
//
// Every document is made with the SAME 5 steps, in the SAME order:
//     1) load the data   2) header   3) body   4) footer   5) render (draw the border)
// The order lives in generate(), which is final, so no child class can change it.
// Each child class only fills in the steps that are different for its document.
public abstract class DocumentGenerator {

    protected static final String LINE = "------------------------------------------------------------";

    // THE TEMPLATE METHOD: the fixed skeleton.
    public final String generate() {
        loadData();
        String document = buildHeader() + buildBody() + buildFooter();
        return render(document);
    }

    // Step 1 - each document loads its own data (and throws if something is missing).
    protected abstract void loadData();

    // The document's title, used in the header.
    protected abstract String getTitle();

    // Step 2 - the same header for every document.
    protected String buildHeader() {
        return AppConfig.getInstance().getOrgName().toUpperCase() + "\n"
                + getTitle() + "\n"
                + "Date: " + LocalDate.now() + "\n"
                + LINE + "\n";
    }

    // Step 3 - each document writes its own body.
    protected abstract String buildBody();

    // Step 4 - a default footer. A child class MAY change it (this is called a "hook").
    protected String buildFooter() {
        return LINE + "\n"
                + "Thank you for supporting " + AppConfig.getInstance().getOrgName() + ".\n";
    }

    // Step 5 - the same border around every document.
    protected String render(String document) {
        String border = "============================================================";
        return border + "\n" + document + border + "\n";
    }

    // Small helper for the children: 1500 -> "EGP 1500.00"
    protected String money(double amount) {
        return "EGP " + String.format("%.2f", amount);
    }
}
