package com.rescue.modules.document.template;

import com.rescue.core.singleton.AppConfig;

import java.time.LocalDate;

// TEMPLATE METHOD pattern (Lab 8) - the parent of every document the rescue prints
// (donation receipt, tax document, volunteer certificate).
//
// Every document is made with the SAME steps, in the SAME order:
//     1) load the data   2) header   3) body   4) footer   5) signature (only if wanted)   6) render (border)
// The superclass defines WHAT happens and in which order.
// The subclasses define HOW the different steps are done.
//
// Hollywood Principle: "Don't call us, we'll call you."
// The child classes never call generate() steps themselves - this parent class calls them when needed.
public abstract class DocumentGenerator {

    protected static final String LINE = "------------------------------------------------------------";

    // THE TEMPLATE METHOD: the fixed skeleton.
    // final = no subclass can change the order of the steps.
    public final String generate() {
        loadData();
        String document = buildHeader() + buildBody() + buildFooter();
        if (wantsSignature()) {
            document = document + buildSignature();
        }
        return render(document);
    }

    // ---------- Abstract methods: every subclass MUST write them ----------

    // Step 1 - each document loads its own data (and throws if something is missing).
    protected abstract void loadData();

    // The document's title, used in the header.
    protected abstract String getTitle();

    // Step 3 - each document writes its own body.
    protected abstract String buildBody();

    // ---------- Concrete methods: the same for every document (final = locked) ----------

    // Step 2 - the same header for every document.
    protected final String buildHeader() {
        return AppConfig.getInstance().getOrgName().toUpperCase() + "\n"
                + getTitle() + "\n"
                + "Date: " + LocalDate.now() + "\n"
                + LINE + "\n";
    }

    // Step 5 - the same signature line, added only when wantsSignature() says yes.
    protected final String buildSignature() {
        return "\n"
                + "Signed: ______________________\n"
                + "        Rescue Coordinator\n";
    }

    // Step 6 - the same border around every document.
    protected final String render(String document) {
        String border = "============================================================";
        return border + "\n" + document + border + "\n";
    }

    // ---------- Hooks: have a default, a subclass MAY override them (it doesn't have to) ----------

    // Step 4 - a default footer. A subclass may write its own footer.
    protected String buildFooter() {
        return LINE + "\n"
                + "Thank you for supporting " + AppConfig.getInstance().getOrgName() + ".\n";
    }

    // Step selection hook: should this document have a signature line?
    // Default is no. A subclass returns true to turn the step on.
    protected boolean wantsSignature() {
        return false;
    }

    // Small helper for the children: 1500 -> "EGP 1500.00"
    protected final String money(double amount) {
        return "EGP " + String.format("%.2f", amount);
    }
}
