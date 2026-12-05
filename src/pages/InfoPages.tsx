import React, { useState } from 'react';
import {
  CheckCircle2,
  Gavel,
  Mail,
  Send,
  Shield,
  ShieldCheck,
  Zap,
} from 'lucide-react';
import { SectionHeader } from '../components/SectionHeader';

export const AboutPage: React.FC = () => {
  return (
    <div className="space-y-6">
      <SectionHeader
        title="About Us"
        subtitle="The story and engineering behind TIBRO TECH ZONE"
      />

      <div className="rounded-3xl bg-forest-surface border border-forest-border p-6 sm:p-8 text-center flex flex-col items-center">
        <img
          src="./assets/tibro-logo.png"
          alt="TIBRO TECH ZONE official logo"
          className="h-14 w-auto object-contain"
        />
        <p className="mt-3 font-display text-lg font-semibold text-neon-green">
          Explore. Download. Experience.
        </p>
        <p className="mt-3 max-w-2xl text-sm sm:text-base text-sage-soft leading-relaxed">
          TIBRO TECH ZONE is a modern Android discovery hub crafted for enthusiasts who want clean
          app curation, transparent version details, and straightforward APK installation guidance
          without cluttered ads or confusing redirects.
        </p>
      </div>

      {/* Founder Spotlight */}
      <div className="rounded-3xl bg-forest-surface border border-forest-border p-6 flex flex-col sm:flex-row items-center gap-6">
        <img
          src="./assets/founder-photo.jpg"
          alt="Ariyan Rakib Tibro — Founder of TIBRO TECH ZONE"
          className="w-24 h-24 rounded-full object-cover border-2 border-neon-green shrink-0"
        />
        <div className="text-center sm:text-left">
          <p className="font-mono text-xs font-bold text-neon-green">FOUNDER &amp; CURATOR</p>
          <h3 className="mt-1 font-display text-xl font-bold text-white">Ariyan Rakib Tibro</h3>
          <p className="mt-1.5 text-sm text-sage-soft/85 max-w-2xl">
            Passionate about Android software, mobile photography, productivity tools, and building
            trustworthy technology experiences.
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        {[
          {
            icon: <ShieldCheck className="w-5 h-5 text-neon-green" />,
            title: 'Curated Catalog Structure',
            desc: 'Every entry organizes package ID, version, file size, Android requirement, and install steps cleanly.',
          },
          {
            icon: <Zap className="w-5 h-5 text-neon-green" />,
            title: 'Fast & Mobile-First',
            desc: 'High-contrast dark forest green interface with instant client-side search across devices.',
          },
          {
            icon: <Shield className="w-5 h-5 text-neon-green" />,
            title: 'Transparent Demo Data',
            desc: 'All initial listings are clearly labeled Demo until verified direct APK links are attached.',
          },
        ].map((pillar) => (
          <div
            key={pillar.title}
            className="rounded-2xl bg-forest-surface border border-forest-border p-5 space-y-2.5"
          >
            <div className="w-10 h-10 rounded-xl bg-forest-elevated border border-forest-border flex items-center justify-center">
              {pillar.icon}
            </div>
            <h4 className="font-display font-bold text-white">{pillar.title}</h4>
            <p className="text-xs sm:text-sm text-sage-muted leading-relaxed">{pillar.desc}</p>
          </div>
        ))}
      </div>
    </div>
  );
};

export const ContactPage: React.FC = () => {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [subject, setSubject] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [sentNotice, setSentNotice] = useState(false);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim() || !email.trim() || !message.trim()) {
      setError('Please fill in your name, email address, and message.');
      return;
    }
    if (!email.includes('@')) {
      setError('Please enter a valid email address.');
      return;
    }
    const mailSubject = encodeURIComponent(
      subject.trim() || `TIBRO TECH ZONE Inquiry from ${name.trim()}`
    );
    const mailBody = encodeURIComponent(
      `Name: ${name.trim()}\nReply-To: ${email.trim()}\n\n${message.trim()}`
    );
    setError(null);
    setSentNotice(true);
    window.location.href = `mailto:ariyanrakibtibro@gmail.com?subject=${mailSubject}&body=${mailBody}`;
  };

  return (
    <div className="space-y-6 max-w-3xl">
      <SectionHeader
        title="Contact Us"
        subtitle="Reach out for app submissions, feedback, or support"
      />

      <div className="rounded-2xl bg-forest-surface border border-forest-border p-5 flex items-center gap-4">
        <div className="w-12 h-12 rounded-xl bg-neon-green/15 flex items-center justify-center text-neon-green shrink-0">
          <Mail className="w-6 h-6" />
        </div>
        <div>
          <p className="font-display font-bold text-white">Direct Marketplace Support</p>
          <p className="font-mono text-xs sm:text-sm text-neon-green">
            ariyanrakibtibro@gmail.com
          </p>
        </div>
      </div>

      <form
        onSubmit={handleSubmit}
        className="rounded-3xl bg-forest-surface border border-forest-border p-6 space-y-4"
      >
        <h3 className="font-display text-lg font-bold text-white">Send a Message</h3>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <label className="block space-y-1.5">
            <span className="text-xs font-semibold text-sage-muted">Your Name</span>
            <input
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="w-full h-11 px-3.5 rounded-xl bg-forest-elevated border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
            />
          </label>
          <label className="block space-y-1.5">
            <span className="text-xs font-semibold text-sage-muted">Email Address</span>
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full h-11 px-3.5 rounded-xl bg-forest-elevated border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
            />
          </label>
        </div>

        <label className="block space-y-1.5">
          <span className="text-xs font-semibold text-sage-muted">Subject</span>
          <input
            type="text"
            value={subject}
            onChange={(e) => setSubject(e.target.value)}
            placeholder="e.g. App Submission or Feedback"
            className="w-full h-11 px-3.5 rounded-xl bg-forest-elevated border border-forest-border text-sm text-white placeholder:text-sage-dim focus:outline-none focus:border-neon-green"
          />
        </label>

        <label className="block space-y-1.5">
          <span className="text-xs font-semibold text-sage-muted">Message</span>
          <textarea
            rows={4}
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            className="w-full p-3.5 rounded-xl bg-forest-elevated border border-forest-border text-sm text-white focus:outline-none focus:border-neon-green"
          />
        </label>

        {error && <p className="text-xs text-rose-400">{error}</p>}

        {sentNotice && (
          <div className="rounded-xl bg-neon-green/10 border border-neon-green/40 p-3 flex items-center gap-2 text-xs text-sage-soft">
            <CheckCircle2 className="w-4 h-4 text-neon-green shrink-0" />
            <span>Opening your email app with your drafted message.</span>
          </div>
        )}

        <button
          type="submit"
          className="w-full h-12 rounded-xl bg-neon-green text-forest-void font-display font-bold text-sm inline-flex items-center justify-center gap-2 hover:brightness-110 transition-all"
        >
          <Send className="w-4 h-4" />
          Compose Email Message
        </button>
      </form>
    </div>
  );
};

interface LegalDocProps {
  title: string;
  subtitle: string;
  icon: React.ReactNode;
  sections: { heading: string; body: string }[];
}

const LegalDocumentPage: React.FC<LegalDocProps> = ({
  title,
  subtitle,
  icon,
  sections,
}) => (
  <div className="space-y-6 max-w-4xl">
    <SectionHeader title={title} subtitle={subtitle} />
    <div className="rounded-3xl bg-forest-surface border border-forest-border p-6 sm:p-8 space-y-6">
      <div className="flex items-center gap-3">
        <div className="w-10 h-10 rounded-xl bg-neon-green/15 flex items-center justify-center text-neon-green">
          {icon}
        </div>
        <h3 className="font-display text-lg font-bold text-white">
          TIBRO TECH ZONE Documentation
        </h3>
      </div>
      <div className="h-px bg-forest-border" />
      <div className="space-y-5">
        {sections.map((sec) => (
          <div key={sec.heading} className="space-y-1.5">
            <h4 className="font-display font-bold text-neon-green">{sec.heading}</h4>
            <p className="text-sm text-sage-soft/90 leading-relaxed">{sec.body}</p>
          </div>
        ))}
      </div>
    </div>
  </div>
);

export const PrivacyPolicyPage: React.FC = () => (
  <LegalDocumentPage
    title="Privacy Policy"
    subtitle="Effective Date: December 2026 • TIBRO TECH ZONE"
    icon={<ShieldCheck className="w-5 h-5" />}
    sections={[
      {
        heading: '1. Information We Collect',
        body: 'TIBRO TECH ZONE does not require account registration, login credentials, or invasive tracking to browse Android app listings. Search queries and category filters run locally in your browser.',
      },
      {
        heading: '2. External APK Links',
        body: 'When verified external APK download links are added by the site administrator, clicking Download APK opens the corresponding hosted package URL. Always review app permissions before installing.',
      },
      {
        heading: '3. Contact Inquiries',
        body: 'If you reach out via the Contact Us page, your message is composed through your own email client so you maintain full control over what you send.',
      },
      {
        heading: '4. Policy Updates',
        body: 'We may update this Privacy Policy as new catalog features or verified APK mirrors are introduced. Revisions will appear directly on this page.',
      },
    ]}
  />
);

export const DisclaimerPage: React.FC = () => (
  <LegalDocumentPage
    title="Disclaimer"
    subtitle="Important Marketplace & APK Notice"
    icon={<Gavel className="w-5 h-5" />}
    sections={[
      {
        heading: '1. Demo Catalog Representation',
        body: 'Entries marked with the DEMO badge use structured demonstration metadata (versions, file sizes, descriptions, and visual previews) to showcase the TIBRO TECH ZONE marketplace layout. No fabricated APK download links are hosted.',
      },
      {
        heading: '2. Sideloading Responsibility',
        body: 'Installing Android APK files outside official device stores requires enabling Install unknown apps. Users should verify developer signatures and file integrity before installing any third-party APK.',
      },
      {
        heading: '3. Trademarks & Independence',
        body: 'TIBRO TECH ZONE is an independent Android app marketplace brand and is not affiliated with, endorsed by, or connected to Google Play or Google LLC.',
      },
      {
        heading: '4. Content Removal Requests',
        body: 'Developers or rights holders requesting updates, verification, or removal of any listing can contact ariyanrakibtibro@gmail.com.',
      },
    ]}
  />
);
