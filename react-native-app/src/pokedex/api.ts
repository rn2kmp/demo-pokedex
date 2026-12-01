import { PokemonClient } from "pokenode-ts";
import { fetchPokemonDetail, fetchPokemonPage } from "react-native-shared";
import type { PokemonDetail, PokemonPage } from "react-native-shared";

export type HttpClient = "axios" | "ktor";

export const imageUrl = (id: number) =>
  `https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${id}.png`;

// pokenode-ts is built on axios.
const pokenode = new PokemonClient();

const idFromUrl = (url: string) => Number(url.match(/\/(\d+)\/?$/)?.[1]);

async function axiosPage(offset: number, limit: number): Promise<PokemonPage> {
  const page = await pokenode.listPokemons(offset, limit);
  return {
    count: page.count,
    hasMore: page.next != null,
    items: page.results.map((r) => {
      const id = idFromUrl(r.url);
      return { id, name: r.name, imageUrl: imageUrl(id) };
    }),
  };
}

async function axiosDetail(id: number): Promise<PokemonDetail> {
  const p = await pokenode.getPokemonById(id);
  return {
    id: p.id,
    name: p.name,
    imageUrl: imageUrl(p.id),
    height: p.height,
    weight: p.weight,
    types: [...p.types].sort((a, b) => a.slot - b.slot).map((t) => t.type.name),
    abilities: [...p.abilities].sort((a, b) => a.slot - b.slot).map((a) => a.ability.name),
    stats: p.stats.map((s) => ({ name: s.stat.name, value: s.base_stat })),
  };
}

/** Same result either way: axios (pokenode-ts) in JS, or Ktor (PokeKotlin) through rn2kmp. */
export const pokeApi = {
  page: (http: HttpClient, offset: number, limit: number) =>
    http === "axios" ? axiosPage(offset, limit) : fetchPokemonPage(offset, limit),
  detail: (http: HttpClient, id: number) =>
    http === "axios" ? axiosDetail(id) : fetchPokemonDetail(id),
};
