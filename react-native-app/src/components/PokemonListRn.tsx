import { Image } from "expo-image";
import { useCallback, useEffect, useRef, useState } from "react";
import { FlatList, Pressable, Text, View } from "react-native";
import { PrimaryButton, Loading } from "@/components/Ui";
import { pokeApi, type HttpClient } from "@/pokedex/api";
import { space, text, useColors } from "@/theme";
import type { PokemonSummary } from "react-native-shared";

const PAGE_SIZE = 30;
const cap = (s: string) => s.charAt(0).toUpperCase() + s.slice(1);

export function PokemonListRn({ http, onPokemonClick }: { http: HttpClient; onPokemonClick: (id: number) => void }) {
  const [items, setItems] = useState<PokemonSummary[]>([]);
  const [hasMore, setHasMore] = useState(true);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const busy = useRef(false);
  const offset = useRef(0);

  const loadMore = useCallback(async () => {
    if (busy.current || !hasMore) return;
    busy.current = true;
    setLoading(true);
    setError(null);
    try {
      const page = await pokeApi.page(http, offset.current, PAGE_SIZE);
      offset.current += page.items.length;
      setItems((prev) => [...prev, ...page.items]);
      setHasMore(page.hasMore);
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
    } finally {
      busy.current = false;
      setLoading(false);
    }
  }, [http, hasMore]);

  useEffect(() => {
    loadMore();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <PokemonListView
      items={items}
      loading={loading}
      error={error}
      loadMore={loadMore}
      onPokemonClick={onPokemonClick}
    />
  );
}

export function PokemonListView({
  items,
  loading,
  error,
  loadMore,
  onPokemonClick,
}: {
  items: PokemonSummary[];
  loading: boolean;
  error: string | null;
  loadMore: () => void;
  onPokemonClick: (id: number) => void;
}) {
  const c = useColors();
  return (
    <FlatList
      style={{ backgroundColor: c.background }}
      data={items}
      keyExtractor={(p) => String(p.id)}
      contentContainerStyle={{ padding: space.screen, gap: space.gap }}
      onEndReached={loadMore}
      onEndReachedThreshold={0.5}
      renderItem={({ item }) => (
        <Pressable
          onPress={() => onPokemonClick(item.id)}
          style={{
            flexDirection: "row",
            alignItems: "center",
            gap: space.cardGap,
            padding: space.cardPadding,
            borderRadius: space.radius,
            backgroundColor: c.card,
          }}
        >
          <Image source={item.imageUrl} style={{ width: 64, height: 64 }} contentFit="contain" />
          <View>
            <Text style={{ fontSize: text.small, color: c.secondary }}>#{item.id}</Text>
            <Text style={{ fontSize: text.name, fontWeight: "600", color: c.text }}>{cap(item.name)}</Text>
          </View>
        </Pressable>
      )}
      ListFooterComponent={
        <View style={{ padding: space.screen, alignItems: "center" }}>
          {error ? <PrimaryButton title={`Retry: ${error}`} onPress={loadMore} /> : loading ? <Loading /> : null}
        </View>
      }
    />
  );
}
