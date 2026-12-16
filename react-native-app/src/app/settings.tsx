import { ScrollView, StyleSheet, Text, View } from "react-native";
import { BelowHeader } from "@/components/BelowHeader";
import { Segmented } from "@/components/Segmented";
import { space, text, useColors } from "@/theme";
import { useSettings, type ScreenName } from "@/settings/settings";

const SECTIONS: { screen: ScreenName; title: string }[] = [
  { screen: "list", title: "List screen" },
  { screen: "detail", title: "Detail screen" },
];

export default function SettingsRoute() {
  const { settings, update } = useSettings();
  const c = useColors();

  return (
    <BelowHeader>
    <ScrollView style={{ backgroundColor: c.background }} contentContainerStyle={styles.content}>
      {SECTIONS.map(({ screen, title }) => {
        const s = settings[screen];
        const compose = s.owner === "kmp";
        const kotlinState = s.state === "kmp";
        return (
          <View key={screen} style={styles.section}>
            <Text style={[styles.title, { color: c.text }]}>{title}</Text>
            <Text style={[styles.label, { color: c.secondary }]}>UI</Text>
            <Segmented
              value={s.owner}
              options={[{ value: "rn", label: "React Native" }, { value: "kmp", label: "KMP (Compose)" }]}
              onChange={(owner) => update(screen, { owner })}
            />
            <Text style={[styles.label, { color: c.secondary }]}>State</Text>
            <Segmented
              value={s.state}
              options={[{ value: "rn", label: "React", disabled: compose }, { value: "kmp", label: "Kotlin (StateFlow)" }]}
              onChange={(state) => update(screen, { state })}
            />
            <Text style={[styles.label, { color: c.secondary }]}>HTTP client</Text>
            <Segmented
              value={s.http}
              options={[{ value: "axios", label: "axios", disabled: kotlinState }, { value: "ktor", label: "Ktor (KMP)" }]}
              onChange={(http) => update(screen, { http })}
            />
            <Text style={[styles.hint, { color: c.secondary }]}>
              {compose
                ? "Compose uses the Kotlin ViewModel and Ktor."
                : kotlinState
                  ? "React Native observes a Kotlin ViewModel using StateFlow and Ktor."
                : s.http === "axios"
                  ? "React Native screen, data from pokenode-ts (axios)."
                  : "React Native screen, data from PokeKotlin (Ktor) through rn2kmp."}
            </Text>
          </View>
        );
      })}
    </ScrollView>
    </BelowHeader>
  );
}

const styles = StyleSheet.create({
  content: { padding: space.screen, gap: 24 },
  section: { gap: 8 },
  title: { fontSize: text.subtitle + 4, fontWeight: "700" },
  label: { fontSize: text.small, fontWeight: "600" },
  hint: { fontSize: text.small },
});
