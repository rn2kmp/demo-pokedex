import AsyncStorage from "@react-native-async-storage/async-storage";
import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import type { HttpClient } from "@/pokedex/api";

export type Owner = "rn" | "kmp";
export type ScreenName = "list" | "detail";
export type ScreenSetting = { owner: Owner; state: Owner; http: HttpClient };
export type Settings = Record<ScreenName, ScreenSetting>;

const KEY = "pokedex.settings";
const DEFAULTS: Settings = {
  list: { owner: "rn", state: "rn", http: "axios" },
  detail: { owner: "rn", state: "rn", http: "axios" },
};

/** A Kotlin layer also owns the layers below it. */
export function normalize(setting: ScreenSetting): ScreenSetting {
  const state = setting.owner === "kmp" ? "kmp" : setting.state;
  const http = state === "kmp" ? "ktor" : setting.http;
  return { ...setting, state, http };
}

type Ctx = { settings: Settings; update: (screen: ScreenName, patch: Partial<ScreenSetting>) => void };
const SettingsContext = createContext<Ctx>({ settings: DEFAULTS, update: () => {} });

export function SettingsProvider({ children }: { children: ReactNode }) {
  const [settings, setSettings] = useState<Settings>(DEFAULTS);
  const [loaded, setLoaded] = useState(false);

  useEffect(() => {
    AsyncStorage.getItem(KEY)
      .then((raw) => {
        if (raw) {
          const saved = JSON.parse(raw) as Partial<Settings>;
          setSettings({
            list: normalize({ ...DEFAULTS.list, ...saved.list }),
            detail: normalize({ ...DEFAULTS.detail, ...saved.detail }),
          });
        }
      })
      .catch(() => {})
      .finally(() => setLoaded(true));
  }, []);

  const update: Ctx["update"] = (screen, patch) =>
    setSettings((prev) => {
      const next = { ...prev, [screen]: normalize({ ...prev[screen], ...patch }) };
      AsyncStorage.setItem(KEY, JSON.stringify(next)).catch(() => {});
      return next;
    });

  if (!loaded) return null;
  return <SettingsContext.Provider value={{ settings, update }}>{children}</SettingsContext.Provider>;
}

export const useSettings = () => useContext(SettingsContext);
