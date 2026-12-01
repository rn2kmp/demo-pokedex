import { useColorScheme } from "react-native";

/**
 * Design tokens, mirrored 1:1 by PokedexTheme.kt on the KMP side so that
 * RN and Compose screens look identical. Keep both files in sync.
 */
export const palette = {
  light: { background: "#FFFFFF", text: "#111111", secondary: "#6B7280", card: "#F2F4F7", track: "#E3E6EA" },
  dark: { background: "#000000", text: "#F5F5F5", secondary: "#9CA3AF", card: "#1C1C1E", track: "#2C2C2E" },
  accent: "#208AEF",
  onAccent: "#FFFFFF",
};

export const space = { screen: 16, gap: 8, cardPadding: 12, cardGap: 12, radius: 12, buttonRadius: 10 };
export const text = { body: 14, small: 12, subtitle: 16, name: 16, title: 24 };

export const useColors = () => ({
  ...palette[useColorScheme() === "dark" ? "dark" : "light"],
  accent: palette.accent,
  onAccent: palette.onAccent,
});
