import { useRouter } from "expo-router";
import { PokemonListScreen } from "react-native-shared";
import { BelowHeader } from "@/components/BelowHeader";
import { PokemonListKotlinState } from "@/components/KotlinStateScreens";
import { PokemonListRn } from "@/components/PokemonListRn";
import { useSettings } from "@/settings/settings";

export default function ListRoute() {
  const router = useRouter();
  const { list } = useSettings().settings;
  const open = (id: number) => router.push({ pathname: "/pokemon/[id]", params: { id } });

  // The key remounts the screen when the setting changes.
  return (
    <BelowHeader>
      {list.owner === "kmp" ? (
        <PokemonListScreen key="kmp" style={{ flex: 1 }} onPokemonClick={open} />
      ) : list.state === "kmp" ? (
        <PokemonListKotlinState onPokemonClick={open} />
      ) : (
        <PokemonListRn key={list.http} http={list.http} onPokemonClick={open} />
      )}
    </BelowHeader>
  );
}
