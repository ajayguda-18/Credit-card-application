package com.hackathon.creditcard.application.service;

import com.hackathon.creditcard.application.entity.ApplicationStatus;
import com.hackathon.creditcard.application.entity.CardWorkflowStage;
import com.hackathon.creditcard.application.entity.CreditCardApplication;
import com.hackathon.creditcard.application.exception.InvalidWorkflowTransitionException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardWorkflowServiceTest {

    private final CardWorkflowService workflowService = new CardWorkflowService();

    @Test
    @DisplayName("Completes full demo card and first-time PIN workflow with fictional reference")
    void completesFullDemoWorkflow() {
        CreditCardApplication app = new CreditCardApplication();
        app.setApplicationNumber("APP-TEST01");
        app.setStatus(ApplicationStatus.APPROVED);
        app.setDecisionCode("PLATINUM");
        app.setCardWorkflowStage(CardWorkflowStage.NOT_ISSUED);

        String ref = workflowService.issueDemoCard(app);
        assertTrue(ref.startsWith("DEMO-PLAT-") && ref.endsWith("-REF"));
        assertEquals(CardWorkflowStage.CARD_ISSUED_DEMO, app.getCardWorkflowStage());

        workflowService.dispatchDemoCard(app);
        assertEquals(CardWorkflowStage.DISPATCHED_DEMO, app.getCardWorkflowStage());

        workflowService.activateDemoCard(app);
        assertEquals(CardWorkflowStage.ACTIVATED_DEMO, app.getCardWorkflowStage());
        assertFalse(app.isDemoPinChanged());

        workflowService.initiatePinChangeDemo(app);
        assertEquals(CardWorkflowStage.PIN_CHANGE_PENDING_DEMO, app.getCardWorkflowStage());

        workflowService.completePinChangeDemo(app);
        assertEquals(CardWorkflowStage.PIN_CHANGED_DEMO, app.getCardWorkflowStage());
        assertTrue(app.isDemoPinChanged());
    }

    @Test
    @DisplayName("Blocks card issuance for non-approved applications")
    void blocksIneligibleApplication() {
        CreditCardApplication app = new CreditCardApplication();
        app.setApplicationNumber("APP-TEST02");
        app.setStatus(ApplicationStatus.DOCUMENTS_REQUIRED);
        app.setCardWorkflowStage(CardWorkflowStage.NOT_ELIGIBLE);

        assertThrows(InvalidWorkflowTransitionException.class, () -> workflowService.issueDemoCard(app));
    }

    @Test
    @DisplayName("Rejects out-of-order workflow transitions")
    void rejectsOutOfOrderTransition() {
        CreditCardApplication app = new CreditCardApplication();
        app.setApplicationNumber("APP-TEST03");
        app.setStatus(ApplicationStatus.APPROVED);
        app.setDecisionCode("GOLD");
        app.setCardWorkflowStage(CardWorkflowStage.NOT_ISSUED);

        assertThrows(InvalidWorkflowTransitionException.class, () -> workflowService.activateDemoCard(app));
        assertThrows(InvalidWorkflowTransitionException.class, () -> workflowService.completePinChangeDemo(app));
    }
}
