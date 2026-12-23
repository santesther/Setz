export type Partida = { id: number; data: string; a: [string, string]; b: [string, string]; pa: number; pb: number };
export type Linha = { id?: number; nome: string; v: number; d: number; saldo: number; aprov: number; seq: string };

export const ESPORTES = {
  VOLEI: { nome: "Vôlei", icone: "🏐", max: 25, unidade: "ponto" },
  FUTEVOLEI: { nome: "Futevôlei", icone: "🏐", max: 25, unidade: "ponto" },
  BEACH_TENNIS: { nome: "Beach tennis", icone: "🎾", max: 99, unidade: "ponto" },
  FUTSAL: { nome: "Futsal", icone: "⚽", max: 25, unidade: "gol" },
  FUTEBOL: { nome: "Futebol", icone: "⚽", max: 25, unidade: "gol" },
} as const;
export type Esporte = keyof typeof ESPORTES;

/** Mesma regra do backend: sem empate e até o máximo do esporte. */
export const placarValido = (esporte: Esporte, a: number, b: number) =>
  a !== b && Math.min(a, b) >= 0 && Math.max(a, b) <= ESPORTES[esporte].max;
export const acirrado = (p: Partida) => Math.abs(p.pa - p.pb) <= 2;
const chave = (d: string[]) => [...d].sort().join(" / ");

export function ranking(partidas: Partida[], por: "dupla" | "atleta"): Linha[] {
  const mapa = new Map<string, { v: number; d: number; saldo: number; res: boolean[] }>();
  for (const p of [...partidas].sort((x, y) => x.data.localeCompare(y.data) || x.id - y.id))
    for (const [time, pro, contra] of [[p.a, p.pa, p.pb], [p.b, p.pb, p.pa]] as const)
      for (const nome of por === "dupla" ? [chave(time)] : time) {
        const e = mapa.get(nome) ?? { v: 0, d: 0, saldo: 0, res: [] };
        const venceu = pro > contra;
        venceu ? e.v++ : e.d++;
        e.saldo += pro - contra;
        e.res.push(venceu);
        mapa.set(nome, e);
      }
  return [...mapa].map(([nome, e]) => {
    const ultimo = e.res.at(-1)!;
    let n = 0;
    while (n < e.res.length && e.res.at(-1 - n) === ultimo) n++;
    return { nome, v: e.v, d: e.d, saldo: e.saldo, aprov: Math.round((100 * e.v) / (e.v + e.d)), seq: n + (ultimo ? "V" : "D") };
  }).sort((x, y) => y.v - x.v || y.aprov - x.aprov || y.saldo - x.saldo || x.nome.localeCompare(y.nome));
}
