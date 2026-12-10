import React from 'react';
import { Globe } from 'lucide-react';
import { SUPPORTED_LANGUAGES, useLanguage } from '../context/LanguageContext';

export default function LanguageToggle({ className = '' }) {
  const { lang, setLang } = useLanguage();

  return (
    <div
      className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-xl bg-white/[0.04] border border-white/10 ${className}`}
    >
      <Globe className="w-3.5 h-3.5 text-emerald-400 shrink-0" />
      <select
        value={lang}
        onChange={(e) => setLang(e.target.value)}
        aria-label="Language"
        className="bg-transparent text-xs font-semibold text-gray-200 focus:outline-none cursor-pointer pr-1"
      >
        {SUPPORTED_LANGUAGES.map((item) => (
          <option
            key={item.code}
            value={item.code}
            className="bg-[#0B0F19] text-gray-100"
          >
            {item.shortLabel} · {item.nativeLabel}
          </option>
        ))}
      </select>
    </div>
  );
}
