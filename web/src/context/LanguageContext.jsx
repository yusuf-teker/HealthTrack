import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import translations from '../i18n/translations.json';

export const WEB_LANGUAGE_KEY = 'ht_web_language';

export const SUPPORTED_LANGUAGES = [
  { code: 'tr', shortLabel: 'TR', nativeLabel: 'Türkçe', dateLocale: 'tr-TR' },
  { code: 'en', shortLabel: 'EN', nativeLabel: 'English', dateLocale: 'en-US' },
  { code: 'de', shortLabel: 'DE', nativeLabel: 'Deutsch', dateLocale: 'de-DE' },
  { code: 'fr', shortLabel: 'FR', nativeLabel: 'Français', dateLocale: 'fr-FR' },
  { code: 'es', shortLabel: 'ES', nativeLabel: 'Español', dateLocale: 'es-ES' },
  { code: 'it', shortLabel: 'IT', nativeLabel: 'Italiano', dateLocale: 'it-IT' },
  { code: 'pt', shortLabel: 'PT', nativeLabel: 'Português', dateLocale: 'pt-PT' },
  { code: 'ru', shortLabel: 'RU', nativeLabel: 'Русский', dateLocale: 'ru-RU' },
  { code: 'ja', shortLabel: 'JA', nativeLabel: '日本語', dateLocale: 'ja-JP' },
  { code: 'ko', shortLabel: 'KO', nativeLabel: '한국어', dateLocale: 'ko-KR' },
  { code: 'zh', shortLabel: 'ZH', nativeLabel: '简体中文', dateLocale: 'zh-CN' },
  { code: 'nl', shortLabel: 'NL', nativeLabel: 'Nederlands', dateLocale: 'nl-NL' },
];

const SUPPORTED_CODES = new Set(SUPPORTED_LANGUAGES.map((l) => l.code));

export function normalizeWebLanguage(raw) {
  if (!raw || typeof raw !== 'string') return null;
  const primary = raw.trim().toLowerCase().replace('_', '-').split('-')[0];
  return SUPPORTED_CODES.has(primary) ? primary : null;
}

export function detectBrowserLanguage() {
  if (typeof navigator !== 'undefined') {
    const raw = navigator.language || navigator.userLanguage || 'en';
    return normalizeWebLanguage(raw) || 'en';
  }
  return 'en';
}

export function getStoredWebLanguage() {
  if (typeof window !== 'undefined' && window.localStorage) {
    try {
      const saved = normalizeWebLanguage(window.localStorage.getItem(WEB_LANGUAGE_KEY));
      if (saved) return saved;
    } catch (_) {}
  }
  return detectBrowserLanguage();
}

export function tWeb(tr, en, lang = getStoredWebLanguage()) {
  if (lang === 'tr') return tr;
  if (lang === 'en') return en;
  return translations?.[lang]?.[en] || en;
}

const LanguageContext = createContext({
  lang: 'en',
  isTr: false,
  dateLocale: 'en-US',
  setLang: () => {},
  t: (tr, en) => en,
});

export function LanguageProvider({ children }) {
  const [lang, setLangState] = useState(() => getStoredWebLanguage());

  const setLang = useCallback((nextLang) => {
    const normalized = normalizeWebLanguage(nextLang) || 'en';
    setLangState(normalized);
    if (typeof window !== 'undefined' && window.localStorage) {
      try {
        window.localStorage.setItem(WEB_LANGUAGE_KEY, normalized);
      } catch (_) {}
    }
  }, []);

  useEffect(() => {
    if (typeof document !== 'undefined') {
      document.documentElement.lang = lang;
    }
  }, [lang]);

  const t = useCallback(
    (tr, en) => tWeb(tr, en, lang),
    [lang]
  );

  const currentMeta = SUPPORTED_LANGUAGES.find((l) => l.code === lang);
  const dateLocale = currentMeta ? currentMeta.dateLocale : 'en-US';

  return (
    <LanguageContext.Provider value={{ lang, isTr: lang === 'tr', dateLocale, setLang, t }}>
      {children}
    </LanguageContext.Provider>
  );
}

export function useLanguage() {
  return useContext(LanguageContext);
}
