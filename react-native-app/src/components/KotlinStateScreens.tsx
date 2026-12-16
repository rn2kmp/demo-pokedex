import { useCallback, useEffect, useState } from "react";
import {
  openPokemonDetail,
  openPokemonList,
  usePokemonDetailState,
  usePokemonListState,
  type PokemonDetailPresenter,
  type PokemonListPresenter,
} from "react-native-shared";
import { PokemonDetailView } from "@/components/PokemonDetailRn";
import { PokemonListView } from "@/components/PokemonListRn";
import { Centered, Loading } from "@/components/Ui";

type Presenter = { close: () => void; release: () => void };

// Each effect owns the handle it acquires, including when React re-runs setup in development.
function usePresenter<T extends Presenter>(open: () => T) {
  const [presenter, setPresenter] = useState<{ open: () => T; value: T }>();

  useEffect(() => {
    const value = open();
    // The native handle is acquired after commit. This render publishes it to the state hook.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    setPresenter({ open, value });
    return () => {
      try {
        value.close();
      } finally {
        value.release();
      }
    };
  }, [open]);

  return presenter;
}

export function PokemonListKotlinState({ onPokemonClick }: { onPokemonClick: (id: number) => void }) {
  const presenter = usePresenter(openPokemonList);
  return presenter ? (
    <KotlinList presenter={presenter.value} onPokemonClick={onPokemonClick} />
  ) : (
    <Centered><Loading /></Centered>
  );
}

function KotlinList({
  presenter,
  onPokemonClick,
}: {
  presenter: PokemonListPresenter;
  onPokemonClick: (id: number) => void;
}) {
  const state = usePokemonListState(presenter);
  return (
    <PokemonListView
      items={state?.items ?? []}
      loading={state?.loading ?? true}
      error={state?.error ?? null}
      loadMore={() => presenter.loadMore()}
      onPokemonClick={onPokemonClick}
    />
  );
}

export function PokemonDetailKotlinState({ id }: { id: number }) {
  const open = useCallback(() => openPokemonDetail(id), [id]);
  const presenter = usePresenter(open);
  return presenter ? (
    <KotlinDetail presenter={presenter.value} current={presenter.open === open} />
  ) : (
    <Centered><Loading /></Centered>
  );
}

function KotlinDetail({ presenter, current }: { presenter: PokemonDetailPresenter; current: boolean }) {
  const state = usePokemonDetailState(presenter);
  return (
    <PokemonDetailView
      detail={current ? state?.pokemon ?? null : null}
      error={current ? state?.error ?? null : null}
      load={() => presenter.retry()}
    />
  );
}
