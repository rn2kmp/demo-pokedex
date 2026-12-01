import { ActivityIndicator, Pressable, Text, View } from "react-native";
import { space, text, useColors } from "@/theme";

export function PrimaryButton({ title, onPress }: { title: string; onPress: () => void }) {
  const c = useColors();
  return (
    <Pressable
      onPress={onPress}
      style={{ backgroundColor: c.accent, borderRadius: space.buttonRadius, paddingHorizontal: 16, paddingVertical: 10 }}
    >
      <Text style={{ color: c.onAccent, fontSize: text.body, fontWeight: "600" }}>{title}</Text>
    </Pressable>
  );
}

export function Loading() {
  const c = useColors();
  return <ActivityIndicator color={c.accent} />;
}

export function Centered({ children }: { children: React.ReactNode }) {
  return <View style={{ flex: 1, alignItems: "center", justifyContent: "center" }}>{children}</View>;
}
