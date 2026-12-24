export type Partida = { id: number; data: string; a: string[]; b: string[]; pa: number; pb: number };
export type Linha = { id?: number; nome: string; v: number; d: number; saldo: number; aprov: number; seq: string };

export type Esporte = "VOLEI" | "FUTEVOLEI" | "BEACH_TENNIS" | "FUTSAL" | "FUTEBOL";
type Regra = { nome: string; icone: string; max: number; unidade: "ponto" | "gol"; jogadores: number; passos?: number[]; oculto?: boolean };

export const ESPORTES: Record<Esporte, Regra> = {
  VOLEI: { nome: "Vôlei", icone: "🏐", max: 25, unidade: "ponto", jogadores: 2 },
  FUTEVOLEI: { nome: "Futevôlei", icone: "⚽", max: 25, unidade: "ponto", jogadores: 2 },
  BEACH_TENNIS: { nome: "Beach tennis", icone: "🎾", max: 50, unidade: "ponto", jogadores: 2, passos: [0, 15, 30, 40, 50] },
  FUTSAL: { nome: "Futsal", icone: "⚽", max: 25, unidade: "gol", jogadores: 5 },
  FUTEBOL: { nome: "Futebol", icone: "⚽", max: 25, unidade: "gol", jogadores: 2, oculto: true },
};

/** Próximo valor do placar (direção 1) ou o anterior (-1). */
export const passo = (esporte: Esporte, atual: number, direcao: 1 | -1) => {
  const { max, passos } = ESPORTES[esporte];
  if (passos) return passos[Math.min(Math.max(passos.indexOf(atual) + direcao, 0), passos.length - 1)];
  return Math.min(Math.max(atual + direcao, 0), max);
};

/** Mesma regra do backend. */
export const placarValido = (esporte: Esporte, a: number, b: number) => {
  const { max, passos } = ESPORTES[esporte];
  return a !== b && [a, b].every(n => (passos ? passos.includes(n) : n >= 0 && n <= max));
};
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