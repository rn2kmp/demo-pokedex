import { Stack, useLocalSearchParams } from "expo-router";
import { PokemonDetailScreen } from "react-native-shared";
import { BelowHeader } from "@/components/BelowHeader";
import { PokemonDetailKotlinState } from "@/components/KotlinStateScreens";
import { PokemonDetailRn } from "@/components/PokemonDetailRn";
import { useSettings } from "@/settings/settings";

export default function DetailRoute() {
  const id = Number(useLocalSearchParams<{ id: string }>().id);
  const { detail } = useSettings().settings;

  return (
    <>
      <Stack.Screen options={{ title: `#${id}` }} />
      <BelowHeader>
        {detail.owner === "kmp" ? (
          <PokemonDetailScreen style={{ flex: 1 }} pokemonId={id} />
        ) : detail.state === "kmp" ? (
          <PokemonDetailKotlinState id={id} />
        ) : (
          <PokemonDetailRn key={`${detail.http}:${id}`} id={id} http={detail.http} />
        )}
      </BelowHeader>
    </>
  );
}
