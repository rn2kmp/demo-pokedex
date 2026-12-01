import { useColors } from "@/theme";
import { Pressable, StyleSheet, Text, View } from "react-native";

type Option<T extends string> = { value: T; label: string; disabled?: boolean };

export function Segmented<T extends string>({
  value,
  options,
  onChange,
}: {
  value: T;
  options: Option<T>[];
  onChange: (value: T) => void;
}) {
  const c = useColors();
  return (
    <View style={[styles.row, { backgroundColor: c.card }]}>
      {options.map((o) => {
        const selected = o.value === value;
        return (
          <Pressable
            key={o.value}
            disabled={o.disabled}
            onPress={() => onChange(o.value)}
            style={[styles.item, selected && { backgroundColor: c.accent }, o.disabled && styles.disabled]}
          >
            <Text style={[styles.text, { color: selected ? c.onAccent : c.text }]}>{o.label}</Text>
          </Pressable>
        );
      })}
    </View>
  );
}

const styles = StyleSheet.create({
  row: { flexDirection: "row", borderRadius: 10, padding: 3, gap: 3 },
  item: { flex: 1, paddingVertical: 10, borderRadius: 8, alignItems: "center" },
  disabled: { opacity: 0.35 },
  text: { fontWeight: "600" },
});
