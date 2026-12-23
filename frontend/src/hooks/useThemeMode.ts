import { useEffect, useState } from 'react';

export type ThemeMode = 'light' | 'dark';

function detectSystemDark(): boolean {
  if (typeof window === 'undefined' || typeof window.matchMedia !== 'function') {
    return true;
  }
  return window.matchMedia('(prefers-color-scheme: dark)').matches;
}

/**
 * Mantém o modo Claro/Escuro 100% em memória (zero localStorage e zero cookies,
 * preservando a política de Privacidade by Design), seguindo automaticamente o
 * tema do dispositivo até que o usuário alterne manualmente no botão Sol/Lua.
 */
export function useThemeMode() {
  const [manualMode, setManualMode] = useState<ThemeMode | null>(null);
  const [systemDark, setSystemDark] = useState<boolean>(() => detectSystemDark());

  useEffect(() => {
    if (typeof window === 'undefined' || typeof window.matchMedia !== 'function') {
      return;
    }
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    const handler = (event: MediaQueryListEvent) => setSystemDark(event.matches);
    mq.addEventListener('change', handler);
    return () => mq.removeEventListener('change', handler);
  }, []);

  const theme: ThemeMode = manualMode ?? (systemDark ? 'dark' : 'light');
  const isDark = theme === 'dark';

  useEffect(() => {
    document.documentElement.dataset.theme = theme;
  }, [theme]);

  const toggleTheme = () => {
    setManualMode((prev) => {
      const current = prev ?? (systemDark ? 'dark' : 'light');
      return current === 'dark' ? 'light' : 'dark';
    });
  };

  return { theme, isDark, toggleTheme };
}
