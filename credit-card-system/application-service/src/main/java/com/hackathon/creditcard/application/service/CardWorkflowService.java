package com.hackathon.creditcard.application.service;

import com.hackathon.creditcard.application.entity.CardWorkflowStage;
import com.hackathon.creditcard.application.entity.CreditCardApplication;
import com.hackathon.creditcard.application.exception.InvalidWorkflowTransitionException;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;

/**
 * Simulates post-approval card issuance and first-time PIN setup stages for hackathon demos.
 * Strictly generates fictional, nonfunctional reference IDs and never accepts or stores real PAN, CVV, or PIN values.
 */
@Service
public class CardWorkflowService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Map<String, String> TIER_PREFIXES = Map.of(
        "PLATINUM", "PLAT",
        "GOLD", "GOLD",
        "VISA", "VISA"
    );

    public String issueDemoCard(CreditCardApplication app) {
        requireEligible(app);
        if (app.getCardWorkflowStage() != CardWorkflowStage.NOT_ISSUED) {
            throw new InvalidWorkflowTransitionException(
                "Demo card can only be issued from stage NOT_ISSUED (current: " + app.getCardWorkflowStage() + ")"
            );
        }
        String prefix = TIER_PREFIXES.getOrDefault(app.getDecisionCode(), "DEMO");
        int randomSegment = 1000 + RANDOM.nextInt(9000);
        String reference = "DEMO-" + prefix + "-" + randomSegment + "-REF";
        app.setDemoCardReference(reference);
        app.setCardWorkflowStage(CardWorkflowStage.CARD_ISSUED_DEMO);
        app.setCardIssuedAt(Instant.now());
        return reference;
    }

    public void dispatchDemoCard(CreditCardApplication app) {
        if (app.getCardWorkflowStage() != CardWorkflowStage.CARD_ISSUED_DEMO) {
            throw new InvalidWorkflowTransitionException(
                "Demo card must be issued before dispatch (current: " + app.getCardWorkflowStage() + ")"
            );
        }
        app.setCardWorkflowStage(CardWorkflowStage.DISPATCHED_DEMO);
        app.setCardDispatchedAt(Instant.now());
    }

    public void activateDemoCard(CreditCardApplication app) {
        if (app.getCardWorkflowStage() != CardWorkflowStage.DISPATCHED_DEMO) {
            throw new InvalidWorkflowTransitionException(
                "Demo card must be dispatched before activation (current: " + app.getCardWorkflowStage() + ")"
            );
        }
        app.setCardWorkflowStage(CardWorkflowStage.ACTIVATED_DEMO);
        app.setCardActivatedAt(Instant.now());
    }

    public void initiatePinChangeDemo(CreditCardApplication app) {
        if (app.getCardWorkflowStage() != CardWorkflowStage.ACTIVATED_DEMO) {
            throw new InvalidWorkflowTransitionException(
                "Demo card must be activated before starting first-time PIN setup (current: " + app.getCardWorkflowStage() + ")"
            );
        }
        app.setCardWorkflowStage(CardWorkflowStage.PIN_CHANGE_PENDING_DEMO);
    }

    public void completePinChangeDemo(CreditCardApplication app) {
        if (app.getCardWorkflowStage() != CardWorkflowStage.ACTIVATED_DEMO
            && app.getCardWorkflowStage() != CardWorkflowStage.PIN_CHANGE_PENDING_DEMO) {
            throw new InvalidWorkflowTransitionException(
                "First-time PIN demo completion requires ACTIVATED_DEMO or PIN_CHANGE_PENDING_DEMO (current: "
                    + app.getCardWorkflowStage() + ")"
            );
        }
        app.setDemoPinChanged(true);
        app.setCardWorkflowStage(CardWorkflowStage.PIN_CHANGED_DEMO);
        app.setPinChangedAt(Instant.now());
    }

    private void requireEligible(CreditCardApplication app) {
        if (app.getCardWorkflowStage() == CardWorkflowStage.NOT_ELIGIBLE) {
            throw new InvalidWorkflowTransitionException(
                "Application " + app.getApplicationNumber() + " is not yet approved for card issuance (status: "
                    + app.getStatus() + ")"
            );
        }
    }
}
