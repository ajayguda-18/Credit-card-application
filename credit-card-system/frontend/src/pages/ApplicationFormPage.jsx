import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/client';
import ErrorAlert from '../components/ErrorAlert';

const EMPTY_FORM = {
  fullName: '',
  email: '',
  phone: '',
  dateOfBirth: '',
  addressLine: '',
  city: '',
  stateCode: '',
  postalCode: '',
  employmentStatus: 'EMPLOYED',
  employerName: '',
  jobTitle: '',
  yearsEmployed: '3',
  annualSalary: '',
  existingCreditCardCount: '0',
  identityDocumentType: 'PASSPORT',
  identityDocumentNumber: ''
};

const DEMO_PRESETS = [
  {
    label: 'Platinum ($250k, 1 card)',
    data: {
      fullName: 'Maya Lin',
      email: 'maya.lin.demo@example.com',
      phone: '+1 415-555-0142',
      dateOfBirth: '1991-04-12',
      addressLine: '420 Market Street, Suite 900',
      city: 'San Francisco',
      stateCode: 'CA',
      postalCode: '94105',
      employmentStatus: 'EMPLOYED',
      employerName: 'Northstar Cloud Systems',
      jobTitle: 'Staff Engineer',
      yearsEmployed: '6',
      annualSalary: '250000',
      existingCreditCardCount: '1',
      identityDocumentType: 'PASSPORT',
      identityDocumentNumber: 'SYN-PLAT-2041'
    }
  },
  {
    label: 'Overlap Rule → Gold ($250k, 2 cards)',
    data: {
      fullName: 'Arjun Patel',
      email: 'arjun.patel.demo@example.com',
      phone: '+1 312-555-0198',
      dateOfBirth: '1988-09-23',
      addressLine: '185 W Adams St',
      city: 'Chicago',
      stateCode: 'IL',
      postalCode: '60603',
      employmentStatus: 'EMPLOYED',
      employerName: 'Midwest Analytics Corp',
      jobTitle: 'Principal Architect',
      yearsEmployed: '8',
      annualSalary: '250000',
      existingCreditCardCount: '2',
      identityDocumentType: 'NATIONAL_ID',
      identityDocumentNumber: 'SYN-OVLP-3002'
    }
  },
  {
    label: 'Visa Boundary ($50k, 0 cards)',
    data: {
      fullName: 'Sofia Alvarez',
      email: 'sofia.alvarez.demo@example.com',
      phone: '+1 512-555-0167',
      dateOfBirth: '1997-02-19',
      addressLine: '601 Congress Ave',
      city: 'Austin',
      stateCode: 'TX',
      postalCode: '78701',
      employmentStatus: 'EMPLOYED',
      employerName: 'BrightPath Logistics',
      jobTitle: 'Operations Associate',
      yearsEmployed: '2',
      annualSalary: '50000',
      existingCreditCardCount: '0',
      identityDocumentType: 'DRIVERS_LICENSE',
      identityDocumentNumber: 'SYN-VISA-1500'
    }
  },
  {
    label: 'Request Docs ($38k, 0 cards)',
    data: {
      fullName: 'Noah Brooks',
      email: 'noah.brooks.demo@example.com',
      phone: '+1 206-555-0124',
      dateOfBirth: '2001-11-05',
      addressLine: '1100 4th Ave',
      city: 'Seattle',
      stateCode: 'WA',
      postalCode: '98101',
      employmentStatus: 'STUDENT',
      employerName: 'Campus Library',
      jobTitle: 'Student Assistant',
      yearsEmployed: '1',
      annualSalary: '38000',
      existingCreditCardCount: '0',
      identityDocumentType: 'NATIONAL_ID',
      identityDocumentNumber: 'SYN-DOCS-0050'
    }
  },
  {
    label: 'Existing Score (DEMO-PASS-5001)',
    data: {
      fullName: 'Elena Rostova',
      email: 'elena.rostova.demo@example.com',
      phone: '+1 617-555-0177',
      dateOfBirth: '1986-06-30',
      addressLine: '75 State Street',
      city: 'Boston',
      stateCode: 'MA',
      postalCode: '02109',
      employmentStatus: 'SELF_EMPLOYED',
      employerName: 'Rostova Design Studio',
      jobTitle: 'Founder',
      yearsEmployed: '10',
      annualSalary: '42000',
      existingCreditCardCount: '0',
      identityDocumentType: 'PASSPORT',
      identityDocumentNumber: 'DEMO-PASS-5001'
    }
  },
  {
    label: 'Unexpected Score 720 (Manual Review)',
    data: {
      fullName: 'Liam O’Connor',
      email: 'liam.oconnor.demo@example.com',
      phone: '+1 303-555-0111',
      dateOfBirth: '1990-01-15',
      addressLine: '1700 Lincoln St',
      city: 'Denver',
      stateCode: 'CO',
      postalCode: '80203',
      employmentStatus: 'CONTRACTOR',
      employerName: 'Summit Advisory',
      jobTitle: 'Consultant',
      yearsEmployed: '4',
      annualSalary: '140000',
      existingCreditCardCount: '1',
      identityDocumentType: 'NATIONAL_ID',
      identityDocumentNumber: 'DEMO-NID-9999'
    }
  }
];

function validateForm(form) {
  const errors = {};
  if (!form.fullName.trim() || form.fullName.trim().length < 2) {
    errors.fullName = 'Full name must be at least 2 characters.';
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email.trim())) {
    errors.email = 'Enter a valid email address.';
  }
  if (!/^[+]?[0-9\-()\s]{7,20}$/.test(form.phone.trim())) {
    errors.phone = 'Enter a valid phone number (7–20 digits/symbols).';
  }
  if (!form.dateOfBirth) {
    errors.dateOfBirth = 'Date of birth is required.';
  } else {
    const dob = new Date(form.dateOfBirth);
    const ageDiff = Date.now() - dob.getTime();
    const age = ageDiff / (1000 * 60 * 60 * 24 * 365.25);
    if (age < 18) {
      errors.dateOfBirth = 'Applicant must be at least 18 years old.';
    }
  }
  if (!form.addressLine.trim()) errors.addressLine = 'Street address is required.';
  if (!form.city.trim()) errors.city = 'City is required.';
  if (!form.stateCode.trim()) errors.stateCode = 'State/province is required.';
  if (!/^[A-Za-z0-9\-\s]{3,20}$/.test(form.postalCode.trim())) {
    errors.postalCode = 'Postal code format is invalid.';
  }
  if ((form.employmentStatus === 'EMPLOYED' || form.employmentStatus === 'CONTRACTOR') && !form.employerName.trim()) {
    errors.employerName = 'Employer name is required for employed or contractor applicants.';
  }
  const years = Number(form.yearsEmployed);
  if (form.yearsEmployed === '' || Number.isNaN(years) || years < 0 || years > 60) {
    errors.yearsEmployed = 'Years employed must be between 0 and 60.';
  }
  const salary = Number(form.annualSalary);
  if (form.annualSalary === '' || Number.isNaN(salary) || salary < 0) {
    errors.annualSalary = 'Annual salary must be 0 or greater.';
  }
  const cards = Number(form.existingCreditCardCount);
  if (form.existingCreditCardCount === '' || Number.isNaN(cards) || !Number.isInteger(cards) || cards < 0 || cards > 50) {
    errors.existingCreditCardCount = 'Existing credit card count must be a whole number (0–50).';
  }
  if (!/^[A-Za-z0-9\-]{4,64}$/.test(form.identityDocumentNumber.trim())) {
    errors.identityDocumentNumber = 'Document number must be 4–64 letters, digits, or hyphens.';
  }
  return errors;
}

export default function ApplicationFormPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState(EMPTY_FORM);
  const [fieldErrors, setFieldErrors] = useState({});
  const [apiError, setApiError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
    if (fieldErrors[name]) {
      setFieldErrors((prev) => ({ ...prev, [name]: undefined }));
    }
  };

  const applyPreset = (presetData) => {
    setForm(presetData);
    setFieldErrors({});
    setApiError(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setApiError(null);
    const clientErrors = validateForm(form);
    if (Object.keys(clientErrors).length > 0) {
      setFieldErrors(clientErrors);
      setApiError({ message: 'Please fix the highlighted validation errors before submitting.' });
      return;
    }

    setSubmitting(true);
    try {
      const payload = {
        ...form,
        yearsEmployed: Number(form.yearsEmployed),
        annualSalary: Number(form.annualSalary),
        existingCreditCardCount: Number(form.existingCreditCardCount)
      };
      const created = await api.submitApplication(payload);
      navigate(`/applications/${created.id}/decision`, { state: { justSubmitted: true } });
    } catch (err) {
      setApiError(err);
      if (err.fieldErrors && Object.keys(err.fieldErrors).length > 0) {
        setFieldErrors(err.fieldErrors);
      }
    } finally {
      setSubmitting(false);
    }
  };

  const renderError = (name) =>
    fieldErrors[name] ? <span className="field-error">{fieldErrors[name]}</span> : null;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Credit Card Application</h1>
          <p className="page-subtitle">
            Instant scoring, priority rule evaluation, and card decision powered by Spring Boot microservices.
          </p>
        </div>
      </div>

      <div className="card">
        <div className="card-title">
          <span>Quick-Fill Fictional Demo Scenarios</span>
          <span className="section-tag">Hackathon Demo Data</span>
        </div>
        <div className="preset-bar">
          {DEMO_PRESETS.map((preset) => (
            <button
              key={preset.label}
              type="button"
              className="preset-chip"
              onClick={() => applyPreset(preset.data)}
            >
              {preset.label}
            </button>
          ))}
        </div>
      </div>

      <ErrorAlert error={apiError} onDismiss={() => setApiError(null)} />

      <form onSubmit={handleSubmit} noValidate>
        <div className="card">
          <div className="card-title">
            <span>1. Customer &amp; Contact Information</span>
            <span className="section-tag">Customer Service</span>
          </div>
          <div className="grid-2">
            <div className="field">
              <label htmlFor="fullName">Full Name <span className="required-star">*</span></label>
              <input id="fullName" name="fullName" value={form.fullName} onChange={handleChange} className={fieldErrors.fullName ? 'invalid' : ''} placeholder="e.g. Maya Lin" />
              {renderError('fullName')}
            </div>
            <div className="field">
              <label htmlFor="email">Email Address <span className="required-star">*</span></label>
              <input id="email" name="email" type="email" value={form.email} onChange={handleChange} className={fieldErrors.email ? 'invalid' : ''} placeholder="name@example.com" />
              {renderError('email')}
            </div>
            <div className="field">
              <label htmlFor="phone">Phone Number <span className="required-star">*</span></label>
              <input id="phone" name="phone" value={form.phone} onChange={handleChange} className={fieldErrors.phone ? 'invalid' : ''} placeholder="+1 415-555-0142" />
              {renderError('phone')}
            </div>
            <div className="field">
              <label htmlFor="dateOfBirth">Date of Birth <span className="required-star">*</span></label>
              <input id="dateOfBirth" name="dateOfBirth" type="date" value={form.dateOfBirth} onChange={handleChange} className={fieldErrors.dateOfBirth ? 'invalid' : ''} />
              {renderError('dateOfBirth')}
            </div>
            <div className="field" style={{ gridColumn: '1 / -1' }}>
              <label htmlFor="addressLine">Street Address <span className="required-star">*</span></label>
              <input id="addressLine" name="addressLine" value={form.addressLine} onChange={handleChange} className={fieldErrors.addressLine ? 'invalid' : ''} placeholder="420 Market Street, Suite 900" />
              {renderError('addressLine')}
            </div>
            <div className="field">
              <label htmlFor="city">City <span className="required-star">*</span></label>
              <input id="city" name="city" value={form.city} onChange={handleChange} className={fieldErrors.city ? 'invalid' : ''} />
              {renderError('city')}
            </div>
            <div className="grid-2">
              <div className="field">
                <label htmlFor="stateCode">State / Province <span className="required-star">*</span></label>
                <input id="stateCode" name="stateCode" value={form.stateCode} onChange={handleChange} className={fieldErrors.stateCode ? 'invalid' : ''} placeholder="CA" />
                {renderError('stateCode')}
              </div>
              <div className="field">
                <label htmlFor="postalCode">Postal Code <span className="required-star">*</span></label>
                <input id="postalCode" name="postalCode" value={form.postalCode} onChange={handleChange} className={fieldErrors.postalCode ? 'invalid' : ''} placeholder="94105" />
                {renderError('postalCode')}
              </div>
            </div>
          </div>
        </div>

        <div className="card">
          <div className="card-title">
            <span>2. Employment &amp; Financial Profile</span>
            <span className="section-tag">Credit Rating Input</span>
          </div>
          <div className="grid-3">
            <div className="field">
              <label htmlFor="employmentStatus">Employment Status <span className="required-star">*</span></label>
              <select id="employmentStatus" name="employmentStatus" value={form.employmentStatus} onChange={handleChange}>
                <option value="EMPLOYED">Employed</option>
                <option value="SELF_EMPLOYED">Self-Employed</option>
                <option value="CONTRACTOR">Contractor</option>
                <option value="STUDENT">Student</option>
                <option value="RETIRED">Retired</option>
                <option value="UNEMPLOYED">Unemployed</option>
              </select>
            </div>
            <div className="field">
              <label htmlFor="employerName">
                Employer Name {(form.employmentStatus === 'EMPLOYED' || form.employmentStatus === 'CONTRACTOR') && <span className="required-star">*</span>}
              </label>
              <input id="employerName" name="employerName" value={form.employerName} onChange={handleChange} className={fieldErrors.employerName ? 'invalid' : ''} placeholder="Company name" />
              {renderError('employerName')}
            </div>
            <div className="field">
              <label htmlFor="jobTitle">Job Title</label>
              <input id="jobTitle" name="jobTitle" value={form.jobTitle} onChange={handleChange} placeholder="e.g. Software Engineer" />
            </div>
            <div className="field">
              <label htmlFor="yearsEmployed">Years Employed <span className="required-star">*</span></label>
              <input id="yearsEmployed" name="yearsEmployed" type="number" min="0" max="60" value={form.yearsEmployed} onChange={handleChange} className={fieldErrors.yearsEmployed ? 'invalid' : ''} />
              {renderError('yearsEmployed')}
            </div>
            <div className="field">
              <label htmlFor="annualSalary">Annual Salary (USD) <span className="required-star">*</span></label>
              <input id="annualSalary" name="annualSalary" type="number" min="0" step="0.01" value={form.annualSalary} onChange={handleChange} className={fieldErrors.annualSalary ? 'invalid' : ''} placeholder="e.g. 120000" />
              {renderError('annualSalary')}
            </div>
            <div className="field">
              <label htmlFor="existingCreditCardCount">Existing Credit Cards <span className="required-star">*</span></label>
              <input id="existingCreditCardCount" name="existingCreditCardCount" type="number" min="0" max="50" value={form.existingCreditCardCount} onChange={handleChange} className={fieldErrors.existingCreditCardCount ? 'invalid' : ''} />
              <span className="field-hint">≥ 2 cards triggers priority fallback score 300 (Gold).</span>
              {renderError('existingCreditCardCount')}
            </div>
          </div>
        </div>

        <div className="card">
          <div className="card-title">
            <span>3. Identity Verification Document</span>
            <span className="section-tag">Bureau Lookup Key</span>
          </div>
          <div className="grid-2">
            <div className="field">
              <label htmlFor="identityDocumentType">Identity Document Type <span className="required-star">*</span></label>
              <select id="identityDocumentType" name="identityDocumentType" value={form.identityDocumentType} onChange={handleChange}>
                <option value="PASSPORT">Passport</option>
                <option value="NATIONAL_ID">National ID</option>
                <option value="DRIVERS_LICENSE">Driver&apos;s License</option>
                <option value="TAX_ID">Tax ID</option>
              </select>
            </div>
            <div className="field">
              <label htmlFor="identityDocumentNumber">Identity Document Number <span className="required-star">*</span></label>
              <input id="identityDocumentNumber" name="identityDocumentNumber" value={form.identityDocumentNumber} onChange={handleChange} className={fieldErrors.identityDocumentNumber ? 'invalid' : ''} placeholder="e.g. DEMO-PASS-5001 or SYN-1001" />
              <span className="field-hint">Pre-seeded bureau IDs: DEMO-PASS-5001 (500), DEMO-NID-3002 (300), DEMO-DL-1503 (150), DEMO-PASS-0050 (50), DEMO-NID-9999 (720).</span>
              {renderError('identityDocumentNumber')}
            </div>
          </div>
        </div>

        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={() => {
              setForm(EMPTY_FORM);
              setFieldErrors({});
              setApiError(null);
            }}
          >
            Clear Form
          </button>
          <button type="submit" className="btn btn-primary" disabled={submitting}>
            {submitting ? 'Evaluating Application...' : 'Submit Application & Calculate Score'}
          </button>
        </div>
      </form>
    </div>
  );
}
