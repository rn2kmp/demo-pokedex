import { useHeaderHeight } from "expo-router/build/react-navigation/elements/index.js";
import { Platform, View } from "react-native";
import type { ReactNode } from "react";

/**
 * On iOS the native header sits on top of the screen content, so everything (React Native or KMP) would start under
 * the title bar. This keeps the content below it. Android already lays content out under the header.
 */
export function BelowHeader({ children }: { children: ReactNode }) {
  const headerHeight = useHeaderHeight();
  return <View style={{ flex: 1, paddingTop: Platform.OS === "ios" ? headerHeight : 0 }}>{children}</View>;
}
