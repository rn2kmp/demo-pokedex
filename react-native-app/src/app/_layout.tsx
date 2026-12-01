import { DarkTheme, DefaultTheme, Link, Stack, ThemeProvider } from "expo-router";
import { SymbolView } from "expo-symbols";
import { useColorScheme } from "react-native";
import { SettingsProvider } from "@/settings/settings";
import { palette } from "@/theme";

export default function RootLayout() {
  const dark = useColorScheme() === "dark";
  const c = palette[dark ? "dark" : "light"];
  const base = dark ? DarkTheme : DefaultTheme;
  const theme = {
    ...base,
    colors: { ...base.colors, background: c.background, card: c.background, text: c.text, primary: palette.accent },
  };

  return (
    <ThemeProvider value={theme}>
      <SettingsProvider>
        <Stack>
          <Stack.Screen
            name="index"
            options={{ title: "Pokédex", headerRight: () => (
                <Link href="/settings" accessibilityLabel="Settings">
                  <SymbolView name={{ ios: "gearshape.fill", android: "settings", web: "settings" }} size={24} tintColor={c.text} />
                </Link>
              ), }}
          />
          <Stack.Screen name="pokemon/[id]" options={{ title: "Pokémon" }} />
          <Stack.Screen name="settings" options={{ title: "Settings", presentation: "modal" }} />
        </Stack>
      </SettingsProvider>
    </ThemeProvider>
  );
}
