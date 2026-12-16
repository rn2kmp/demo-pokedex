import { Image } from "expo-image";
import { useCallback, useEffect, useState } from "react";
import { ScrollView, Text, View } from "react-native";
import { Centered, Loading, PrimaryButton } from "@/components/Ui";
import { pokeApi, type HttpClient } from "@/pokedex/api";
import { space, text, useColors } from "@/theme";
import type { PokemonDetail } from "react-native-shared";

const cap = (s: string) => s.charAt(0).toUpperCase() + s.slice(1);
// Height in decimetres / weight in hectograms -> "1" or "0.7", same output as the Compose screen.
const tenths = (v: number) => (v % 10 === 0 ? `${v / 10}` : `${Math.floor(v / 10)}.${v % 10}`);

export function PokemonDetailRn({ id, http }: { id: number; http: HttpClient }) {
  const [detail, setDetail] = useState<PokemonDetail | null>(null);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(() => {
    pokeApi.detail(http, id).then(setDetail, (e) => setError(e instanceof Error ? e.message : String(e)));
  }, [http, id]);

  useEffect(load, [load]);

  const retry = () => {
    setError(null);
    load();
  };

  return <PokemonDetailView detail={detail} error={error} load={retry} />;
}

export function PokemonDetailView({
  detail,
  error,
  load,
}: {
  detail: PokemonDetail | null;
  error: string | null;
  load: () => void;
}) {
  const c = useColors();
  const body = { fontSize: text.body, color: c.text };

  if (error) return <Centered><PrimaryButton title={`Retry: ${error}`} onPress={load} /></Centered>;
  if (!detail) return <Centered><Loading /></Centered>;

  return (
    <ScrollView
      style={{ backgroundColor: c.background }}
      contentContainerStyle={{ padding: space.screen, alignItems: "center", gap: space.gap }}
    >
      <Image source={detail.imageUrl} style={{ width: 220, height: 220 }} contentFit="contain" />
      <Text style={{ fontSize: text.title, fontWeight: "700", color: c.text }}>#{detail.id} {cap(detail.name)}</Text>
      <Text style={{ fontSize: text.subtitle, fontWeight: "500", color: c.text }}>{detail.types.join(" / ")}</Text>
      <Text style={body}>Height: {tenths(detail.height)} m · Weight: {tenths(detail.weight)} kg</Text>
      <Text style={body}>Abilities: {detail.abilities.join(", ")}</Text>
      <View style={{ alignSelf: "stretch", gap: 8, marginTop: space.gap }}>
        {detail.stats.map((s) => (
          <View key={s.name} style={{ flexDirection: "row", alignItems: "center" }}>
            <Text style={[body, { width: 130 }]}>{s.name}</Text>
            <Text style={[body, { width: 36 }]}>{s.value}</Text>
            <View style={{ flex: 1, height: 6, borderRadius: 3, backgroundColor: c.track }}>
              <View style={{ height: 6, borderRadius: 3, backgroundColor: c.accent, width: `${Math.min(s.value / 200, 1) * 100}%` }} />
            </View>
          </View>
        ))}
      </View>
    </ScrollView>
  );
}
