package com.rescue.modules.document;

import com.rescue.modules.document.template.DocumentGenerator;
import com.rescue.modules.document.template.DonationReceiptGenerator;
import com.rescue.modules.document.template.TaxDocumentGenerator;
import com.rescue.modules.document.template.VolunteerCertificateGenerator;

// The controller of the Documents screen.
// It picks the right generator and calls generate(). Every generator follows the same
// Template Method steps, so the controller treats all three the same way.
public class DocumentController {

    private final DocumentView view;

    public DocumentController(DocumentView view) {
        this.view = view;
        view.addGenerateListener(e -> generate());
        view.addDocumentTypeListener(e -> documentTypeChanged());
        view.getBackBtn().addActionListener(e -> view.dispose());
    }

    public DocumentView getView() {
        return view;
    }

    private void generate() {
        String input = view.getInput();
        if (input.isEmpty()) {
            view.showMessage("Please fill in the box first.");
            return;
        }

        try {
            DocumentGenerator generator;
            String type = view.getDocumentType();
            if (type.equals(DocumentView.RECEIPT)) {
                generator = new DonationReceiptGenerator(Integer.parseInt(input));
            } else if (type.equals(DocumentView.TAX)) {
                generator = new TaxDocumentGenerator(input);
            } else {
                generator = new VolunteerCertificateGenerator(Integer.parseInt(input));
            }
            view.showDocument(generator.generate());
        } catch (NumberFormatException ex) {
            view.showMessage("Please enter a number.");
        } catch (IllegalArgumentException ex) {
            view.showMessage(ex.getMessage());
        }
    }

    // Each document is looked up by something different.
    private void documentTypeChanged() {
        String type = view.getDocumentType();
        if (type.equals(DocumentView.RECEIPT)) {
            view.setInputLabel("Donation ID");
        } else if (type.equals(DocumentView.TAX)) {
            view.setInputLabel("Donor email");
        } else {
            view.setInputLabel("Volunteer ID");
        }
        view.clearInput();
        view.showDocument("");
    }
}
