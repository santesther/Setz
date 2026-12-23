import type { ReactNode } from "react";
import { Logo } from "./Logo";
import { sair } from "./api";

const ITENS = { inicio: "Início", circulos: "Círculos", perfil: "Perfil" } as const;
export type Pagina = keyof typeof ITENS;

/** Barra embaixo no celular e na lateral em telas maiores. */
export function Moldura({ atual, ir, children }: { atual: Pagina; ir: (p: Pagina) => void; children: ReactNode }) {
  const item = "flex min-h-13 min-w-0 flex-1 flex-col items-center justify-center rounded-button text-sm font-semibold md:flex-none lg:items-start lg:px-4";
  return (
    <div className="md:flex">
      <nav aria-label="Principal" className="fixed inset-x-0 bottom-0 z-10 flex gap-1 border-t-2 border-ink/10 bg-surface p-2 pb-[max(.5rem,env(safe-area-inset-bottom))] md:sticky md:top-0 md:bottom-auto md:h-dvh md:w-28 md:shrink-0 md:flex-col md:self-start md:border-t-0 md:border-r-2 lg:w-56">
        <button className="mb-4 hidden items-center justify-center gap-2 md:flex" onClick={() => ir("inicio")}>
          <img src="/icon.svg" alt="Início" className="size-10" /><Logo className="hidden text-3xl lg:inline" />
        </button>
        {(Object.keys(ITENS) as Pagina[]).map(p => (
          <button key={p} aria-current={p === atual ? "page" : undefined} className={`${item} ${p === atual ? "bg-primary text-ocean" : ""}`} onClick={() => ir(p)}>
            {ITENS[p]}
          </button>))}
        <button className={`${item} md:mt-auto`} onClick={sair}>Sair</button>
      </nav>
      <div className="min-w-0 flex-1 pb-24 md:pb-0">{children}</div>
    </div>
  );
}
