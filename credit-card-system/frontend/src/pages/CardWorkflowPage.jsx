import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api } from '../api/client';
import AuditTimeline from '../components/AuditTimeline';
import ErrorAlert from '../components/ErrorAlert';
import { DecisionBadge, StatusBadge } from '../components/StatusBadge';
import { formatDateTime, humanize } from '../utils/format';

const WORKFLOW_STEPS = [
  { key: 'CARD_ISSUED_DEMO', label: 'Issue Demo Card', field: 'cardIssuedAt' },
  { key: 'DISPATCHED_DEMO', label: 'Dispatch Simulated', field: 'cardDispatchedAt' },
  { key: 'ACTIVATED_DEMO', label: 'Card Activated', field: 'cardActivatedAt' },
  { key: 'PIN_CHANGE_PENDING_DEMO', label: 'First-Time PIN Stage', field: null },
  { key: 'PIN_CHANGED_DEMO', label: 'PIN Setup Completed', field: 'pinChangedAt' }
];

const STAGE_ORDER = {
  NOT_ELIGIBLE: -1,
  NOT_ISSUED: 0,
  CARD_ISSUED_DEMO: 1,
  DISPATCHED_DEMO: 2,
  ACTIVATED_DEMO: 3,
  PIN_CHANGE_PENDING_DEMO: 4,
  PIN_CHANGED_DEMO: 5
};

export default function CardWorkflowPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [applications, setApplications] = useState([]);
  const [app, setApp] = useState(null);
  const [auditEvents, setAuditEvents] = useState([]);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadApplication = async (targetId) => {
    const [updated, events] = await Promise.all([
      api.getApplicationById(targetId),
      api.getApplicationAudit(targetId).catch(() => [])
    ]);
    setApp(updated);
    setAuditEvents(events);
  };

  useEffect(() => {
    let active = true;
    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const allApps = await api.getApplications();
        if (!active) return;
        setApplications(allApps);
        const chosenId = id || (allApps[0] ? allApps[0].id : null);
        if (chosenId) {
          await loadApplication(chosenId);
        } else {
          setApp(null);
        }
      } catch (err) {
        if (active) setError(err);
      } finally {
        if (active) setLoading(false);
      }
    };
    load();
    return () => {
      active = false;
    };
  }, [id]);

  const runStageAction = async (actionFn) => {
    if (!app) return;
    setBusy(true);
    setError(null);
    try {
      const updated = await actionFn(app.id);
      setApp(updated);
      const events = await api.getApplicationAudit(app.id).catch(() => []);
      setAuditEvents(events);
    } catch (err) {
      setError(err);
    } finally {
      setBusy(false);
    }
  };

  const currentRank = app ? STAGE_ORDER[app.cardWorkflowStage] ?? -1 : -1;
  const cardTheme = ['PLATINUM', 'GOLD', 'VISA'].includes(app?.decisionCode) ? app.decisionCode : 'DEFAULT';

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Demo Card &amp; First-Time PIN Workflow</h1>
          <p className="page-subtitle">
            Simulated post-approval lifecycle stages using fictional, nonfunctional card references.
          </p>
        </div>
        {applications.length > 0 && (
          <div className="field" style={{ minWidth: '260px' }}>
            <select
              aria-label="Select application"
              value={app?.id || ''}
              onChange={(e) => navigate(`/applications/${e.target.value}/card-workflow`)}
            >
              {applications.map((item) => (
                <option key={item.id} value={item.id}>
                  {item.applicationNumber} — {item.customerName} ({item.decisionLabel})
                </option>
              ))}
            </select>
          </div>
        )}
      </div>

      <div className="alert alert-warning">
        <strong>Security &amp; Compliance Notice (Prototype Only):</strong>{' '}
        This workflow uses <strong>fictional, nonfunctional card references</strong> (e.g., <code>DEMO-PLAT-4092-REF</code>).
        No real card numbers (PAN), CVVs, or PINs are generated, collected, transmitted, or stored.
        In production, card issuance and PIN management must be delegated to an approved PCI-DSS banking core and HSM.
      </div>

      <ErrorAlert error={error} onDismiss={() => setError(null)} />

      {loading ? (
        <div className="card">Loading workflow...</div>
      ) : !app ? (
        <div className="card">
          <div className="alert alert-info" style={{ marginBottom: 0 }}>
            No applications found. <Link to="/">Apply for a credit card</Link> to explore the demo card workflow.
          </div>
        </div>
      ) : (
        <>
          <div className="card">
            <div className="grid-2" style={{ alignItems: 'center' }}>
              <div style={{ display: 'flex', justifyContent: 'center' }}>
                <div className={`demo-card-visual ${cardTheme}`}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <span style={{ fontWeight: 800, letterSpacing: '0.04em' }}>AURABANK DEMO</span>
                    <span className="badge" style={{ background: 'rgba(255,255,255,0.2)', color: '#fff' }}>
                      NONFUNCTIONAL
                    </span>
                  </div>
                  <div>
                    <div style={{ fontSize: '0.68rem', opacity: 0.78, letterSpacing: '0.08em', textTransform: 'uppercase' }}>
                      Prototype Card Reference
                    </div>
                    <div className="demo-card-ref">
                      {app.demoCardReference || 'DEMO-PENDING-REF'}
                    </div>
                  </div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end' }}>
                    <div>
                      <div style={{ fontSize: '0.65rem', opacity: 0.75, textTransform: 'uppercase' }}>Cardholder</div>
                      <div style={{ fontWeight: 700, fontSize: '0.98rem' }}>{app.customerName.toUpperCase()}</div>
                    </div>
                    <div style={{ textAlign: 'right' }}>
                      <div style={{ fontSize: '0.65rem', opacity: 0.75, textTransform: 'uppercase' }}>Tier / Limit</div>
                      <div style={{ fontWeight: 700, fontSize: '0.92rem' }}>
                        {app.decisionLabel} · {app.formattedCreditLimit}
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <div>
                <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '0.75rem' }}>
                  <StatusBadge status={app.status} />
                  <DecisionBadge code={app.decisionCode} label={app.decisionLabel} />
                  <span className="badge badge-neutral">Stage: {humanize(app.cardWorkflowStage)}</span>
                </div>
                <h2 style={{ margin: '0 0 0.5rem' }}>{app.applicationNumber}</h2>
                <p style={{ margin: '0 0 1rem', color: 'var(--ink-muted)', fontSize: '0.92rem' }}>
                  {currentRank < 0
                    ? 'Card issuance is paused because this application is not approved yet. You can approve it from the Application Status page using the Underwriter Override demo tool.'
                    : app.demoPinChanged
                      ? 'All demo card issuance and first-time PIN setup stages are complete.'
                      : 'Advance the workflow below step-by-step. Each transition is recorded in the Audit Service.'}
                </p>

                <div style={{ display: 'flex', gap: '0.6rem', flexWrap: 'wrap' }}>
                  {currentRank === 0 && (
                    <button
                      type="button"
                      className="btn btn-primary"
                      disabled={busy}
                      onClick={() => runStageAction(api.issueDemoCard)}
                    >
                      1. Issue Demo Card Reference
                    </button>
                  )}
                  {currentRank === 1 && (
                    <button
                      type="button"
                      className="btn btn-primary"
                      disabled={busy}
                      onClick={() => runStageAction(api.dispatchDemoCard)}
                    >
                      2. Mark Demo Card Dispatched
                    </button>
                  )}
                  {currentRank === 2 && (
                    <button
                      type="button"
                      className="btn btn-primary"
                      disabled={busy}
                      onClick={() => runStageAction(api.activateDemoCard)}
                    >
                      3. Activate Demo Card
                    </button>
                  )}
                  {currentRank === 3 && (
                    <button
                      type="button"
                      className="btn btn-primary"
                      disabled={busy}
                      onClick={() => runStageAction(api.initiatePinChange)}
                    >
                      4. Start First-Time PIN Stage
                    </button>
                  )}
                  {(currentRank === 3 || currentRank === 4) && (
                    <button
                      type="button"
                      className="btn btn-success"
                      disabled={busy}
                      onClick={() => runStageAction(api.completePinChange)}
                    >
                      5. Complete PIN Setup (Demo Confirmation)
                    </button>
                  )}
                  {currentRank < 0 && (
                    <Link to="/applications" className="btn btn-secondary">
                      Go to Application Status
                    </Link>
                  )}
                </div>
                {(currentRank === 3 || currentRank === 4) && (
                  <p className="field-hint" style={{ marginTop: '0.65rem' }}>
                    Note: Intentionally no PIN input box is shown. Real PIN entry occurs inside the approved banking system&apos;s secure channel.
                  </p>
                )}
              </div>
            </div>
          </div>

          <div className="card">
            <div className="card-title">
              <span>Workflow Stage Progress</span>
              <span className="section-tag">Application Service</span>
            </div>
            <div className="stepper">
              {WORKFLOW_STEPS.map((step, index) => {
                const stepRank = index + 1;
                const isDone = currentRank >= stepRank;
                const isCurrent = currentRank + 1 === stepRank && currentRank >= 0;
                const timestamp = step.field ? app[step.field] : null;
                return (
                  <div
                    key={step.key}
                    className={`step-box ${isDone ? 'done' : isCurrent ? 'current' : ''}`}
                  >
                    <div className="step-num">Stage {stepRank}</div>
                    <div className="step-label">{step.label}</div>
                    <div className="step-time">
                      {isDone ? (timestamp ? formatDateTime(timestamp) : 'Completed') : isCurrent ? 'Next step' : 'Pending'}
                    </div>
                  </div>
                );
              })}
            </div>
          </div>

          <div className="card">
            <div className="card-title">
              <span>Application Audit Timeline</span>
              <span className="section-tag">Live Events</span>
            </div>
            <AuditTimeline events={auditEvents} />
          </div>
        </>
      )}
    </div>
  );
}
