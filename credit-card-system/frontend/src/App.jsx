import React from 'react';
import { Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar';
import ApplicationFormPage from './pages/ApplicationFormPage';
import ApplicationStatusPage from './pages/ApplicationStatusPage';
import ScoreDecisionPage from './pages/ScoreDecisionPage';
import CardWorkflowPage from './pages/CardWorkflowPage';

export default function App() {
  return (
    <div>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/" element={<ApplicationFormPage />} />
          <Route path="/applications" element={<ApplicationStatusPage />} />
          <Route path="/decision" element={<ScoreDecisionPage />} />
          <Route path="/applications/:id/decision" element={<ScoreDecisionPage />} />
          <Route path="/card-workflow" element={<CardWorkflowPage />} />
          <Route path="/applications/:id/card-workflow" element={<CardWorkflowPage />} />
        </Routes>
      </main>
      <footer className="footer">
        AuraBank CardFlow · Hackathon Microservices Prototype · Uses fictional customer data and nonfunctional demo card references only.
      </footer>
    </div>
  );
}
