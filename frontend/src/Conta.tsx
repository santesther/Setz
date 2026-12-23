import { useEffect, useState, type FormEvent, type ReactNode } from "react";
import { Logo } from "./Logo";
import { api, sair } from "./api";
import type { Linha, Partida } from "./rules";

export type Atleta = { userId: number; nome: string };
export type Nova = { dataJogo: string; tipoPlacar: number; duplaA: object; duplaB: object; placarA: number; placarB: number };
export type Dados = { atletas: Atleta[]; partidas: Partida[]; duplas: Linha[]; individuais: Linha[];
  reis?: string; lavada?: Partida; circulo: string; voltar: () => void;
  eu: { id: number; nome: string; email: string; dataNascimento: string; alturaCm: number }; atualizar: () => Promise<void>; registrar: (n: Nova) => Promise<void> };

const campo = "h-11 w-full rounded-button border-2 border-ink/20 bg-surface px-2";
const botao = "h-13 rounded-button bg-primary px-4 font-semibold text-ocean";
const linha = (e: any): Linha => ({ id: e.id, nome: e.nome, v: e.vitorias, d: e.derrotas, saldo: e.saldo,
  aprov: Math.round(e.aproveitamento), seq: e.sequenciaAtual + (e.sequenciaTipo === "VITORIA" ? "V" : "D") });
const jogo = (m: any): Partida => ({ id: m.id, data: m.dataJogo, tipo: m.tipoPlacar,
  a: m.duplaA.split(" / "), b: m.duplaB.split(" / "), pa: m.placarA, pb: m.placarB });

/** 161 → "1,61": só dígitos, no máximo três. */
const metros = (v: string) => { const d = v.replace(/\D/g, "").slice(0, 3); return d.length > 1 ? `${d[0]},${d.slice(1)}` : d; };
const centimetros = (v: string) => Number(v.replace(/\D/g, ""));

export function Form({ campos, acao, enviar }: { campos: [string, string, string, string?][]; acao: string; enviar: (v: Record<string, string>) => Promise<unknown> }) {
  const [erro, setErro] = useState("");
  const [ok, setOk] = useState(false);
  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault(); setErro(""); setOk(false);
    const form = e.currentTarget;
    try {
      await enviar(Object.fromEntries(new FormData(form)) as Record<string, string>);
      setOk(true); if (campos.some(c => c[2] === "password")) form.reset();
    }
    catch (x) { setErro((x as Error).message); }
  };
  return (
    <form onSubmit={submit} className="flex flex-col gap-2">
      {campos.map(([nome, rotulo, tipo, valor]) => <label key={nome} className="text-sm font-semibold">{rotulo}<input name={nome} defaultValue={valor} required className={campo}
        {...(tipo === "altura"
          ? { type: "text", inputMode: "numeric" as const, placeholder: "1,61", pattern: "\\d,\\d\\d", title: "Digite os três números da altura, como 1,61",
              onInput: (e: FormEvent<HTMLInputElement>) => { e.currentTarget.value = metros(e.currentTarget.value); } }
          : { type: tipo })} /></label>)}
      <button className={botao}>{acao}</button>
      {erro && <p role="alert" className="font-semibold text-loss">{erro}</p>}
      {ok && acao.startsWith("Salvar") && <p role="status" className="font-semibold text-win">Alterações salvas.</p>}
    </form>
  );
}

function Convite({ nome, codigo }: { nome: string; codigo: string }) {
  const [copiado, setCopiado] = useState(false);
  const compartilhar = async () => {
    const text = `Entre no meu círculo "${nome}" no Setz com o código ${codigo}`;
    if (navigator.share) return navigator.share({ title: "Setz", text }).catch(() => {});
    try { await navigator.clipboard.writeText(text); setCopiado(true); setTimeout(() => setCopiado(false), 2000); }
    catch { window.prompt("Copie o convite:", text); }
  };
  return (
    <div className="flex w-full items-center justify-between gap-3 rounded-card border-2 border-ink/20 bg-surface p-3">
      <p className="min-w-0 text-sm">Convite do círculo<strong className="block font-display text-xl tracking-wide">{codigo}</strong></p>
      <button className="min-h-11 shrink-0 rounded-button bg-primary px-4 font-semibold text-ocean" onClick={compartilhar}>
        <span aria-live="polite">{copiado ? "Copiado" : "Compartilhar"}</span></button>
    </div>
  );
}

function MeuPerfil({ voltar }: { voltar: () => void }) {
  const [eu, setEu] = useState<Dados["eu"]>();
  const [erro, setErro] = useState("");
  useEffect(() => { api("/users/me").then(setEu).catch(e => setErro(e.message)); }, []);
  const cartao = "rounded-card border-2 border-ink/20 bg-surface p-4";
  return (
    <main className="mx-auto flex min-h-dvh w-full max-w-md flex-col gap-4 p-4">
      <div className="flex items-center gap-3">
        <button aria-label="Voltar" className="grid size-11 place-items-center rounded-button border-2 border-ink text-2xl" onClick={voltar}>←</button>
        <h1 className="font-display text-[28px]">Meu perfil</h1>
      </div>
      {erro && <p role="alert" className="text-loss">{erro}</p>}
      {!eu ? !erro && <p>Carregando</p> : <>
        <section className={cartao}><h2 className="mb-2 font-display text-xl">Meus dados</h2>
          <Form acao="Salvar dados" campos={[["nome", "Nome", "text", eu.nome], ["email", "E-mail", "email", eu.email],
            ["dataNascimento", "Data de nascimento", "date", eu.dataNascimento], ["alturaCm", "Altura (m)", "altura", metros(String(eu.alturaCm).padStart(3, "0"))]]}
            enviar={v => api("/users/me", { ...v, alturaCm: centimetros(v.alturaCm) }, "PUT")} /></section>
        <section className={cartao}><h2 className="mb-2 font-display text-xl">Trocar senha</h2>
          <Form acao="Salvar nova senha" campos={[["senhaAtual", "Senha atual", "password"], ["novaSenha", "Nova senha (mínimo 8 caracteres)", "password"]]}
            enviar={v => api("/users/me/password", v, "PUT")} /></section>
      </>}
      <button className="min-h-13 rounded-button border-2 border-ink font-semibold" onClick={sair}>Sair da conta</button>
    </main>
  );
}

export function Conta({ children }: { children: (d: Dados) => ReactNode }) {
  const [logado, setLogado] = useState(!!localStorage.getItem("token"));
  const [novo, setNovo] = useState(false);
  const [circulos, setCirculos] = useState<any[]>();
  const [circulo, setCirculo] = useState<any>();
  const [temporadas, setTemporadas] = useState<any[]>();
  const [dados, setDados] = useState<Omit<Dados, "registrar" | "circulo" | "voltar" | "atualizar">>();
  const [erro, setErro] = useState("");
  const [verPerfil, setVerPerfil] = useState(false);
  const falhou = (e: Error) => setErro(e.message);
  const ativa = temporadas?.find(t => t.status === "ATIVA");
  const base = `/circles/${circulo?.id}`;

  const listarCirculos = async () => {
    const lista: any[] = await api("/circles");
    setCirculos(await Promise.all(lista.map(async c => ({ ...c,
      ativo: (await api(`/circles/${c.id}/seasons`)).some((t: any) => t.status === "ATIVA") }))));
  };
  const voltar = () => {
    setCirculo(undefined); setTemporadas(undefined); setDados(undefined); setErro(""); location.hash = "";
    listarCirculos().catch(falhou);
  };
  const botaoVoltar = <button className="min-h-11 self-start rounded-button border-2 border-ink px-4 font-semibold" onClick={voltar}>← Meus círculos</button>;
  const listarTemporadas = () => api(`${base}/seasons`).then(setTemporadas);
  const carregar = async () => {
    const s = `${base}/seasons/${ativa.id}`;
    const [eu, atletas, partidas, r] = await Promise.all([api("/users/me"), api(`${base}/members`), api(`${s}/matches`), api(`${s}/ranking`)]);
    setDados({ eu, atletas, partidas: partidas.map(jogo), duplas: r.duplas.map(linha), individuais: r.jogadores.map(linha),
      reis: r.destaques.reisDaEmocao?.nome, lavada: r.maiorLavada ? jogo(r.maiorLavada) : undefined });
  };
  useEffect(() => { if (logado) listarCirculos().catch(falhou); }, [logado]);
  useEffect(() => { if (circulo) listarTemporadas().catch(falhou); }, [circulo]);
  useEffect(() => { if (ativa) carregar().catch(falhou); }, [ativa?.id]);

  const entrar = async (v: Record<string, string>) => {
    if (novo) {
      const h = centimetros(v.altura);
      await api("/auth/register", { ...v, alturaMetros: Math.floor(h / 100), alturaCentimetros: h % 100 });
    }
    localStorage.setItem("token", (await api("/auth/login", { email: v.email, senha: v.senha })).accessToken);
    setLogado(true);
  };
  const caixa = (titulo: string, filhos: ReactNode) => (
    <main className="mx-auto flex min-h-dvh w-full max-w-md flex-col justify-center gap-4 p-4">
      <h1 className="font-display text-[28px]">{titulo}</h1>
      {erro && <p role="alert" className="text-loss">{erro}</p>}
      {filhos}
      {logado && <button className="h-11 underline" onClick={sair}>Sair</button>}
    </main>
  );

  if (!logado) return (
    <main className="flex min-h-dvh flex-col items-center justify-center gap-6 overflow-hidden p-4">
      <header className="flex flex-col items-center gap-2 text-center">
        <span className="quica text-4xl" aria-hidden="true">🏐</span>
        <Logo className="raio text-7xl md:text-8xl" />
        <p className="sobe font-display text-2xl">Todo ponto conta.</p>
        <p className="sobe">Sua areia. Seu círculo. Seu ranking.</p>
      </header>
      <section className="sobe flex w-full max-w-sm flex-col gap-3 rounded-card border-2 border-ink/20 bg-surface p-5">
        <h1 className="text-center font-display text-2xl">{novo ? "Criar conta" : "Entrar"}</h1>
        <Form key={String(novo)} acao={novo ? "Criar conta" : "Entrar"} enviar={entrar} campos={[
          ...(novo ? [["nome", "Nome", "text"], ["dataNascimento", "Data de nascimento", "date"], ["altura", "Altura (m)", "altura"]] as [string, string, string][] : []),
          ["email", "E-mail", "email"], ["senha", "Senha (mínimo 8 caracteres)", "password"]]} />
        <button className="h-11 underline" onClick={() => setNovo(!novo)}>{novo ? "Já tenho conta" : "Criar conta"}</button>
      </section>
    </main>
  );

  const cartao = "rounded-card border-2 border-ink/20 bg-surface p-4";
  if (!circulo && verPerfil) return <MeuPerfil voltar={() => setVerPerfil(false)} />;
  if (!circulo) return (
    <main className="mx-auto flex min-h-dvh w-full max-w-3xl flex-col gap-4 p-4">
      <div className="flex justify-end gap-2">
        <button className="min-h-11 rounded-button border-2 border-ink px-4 font-semibold" onClick={() => setVerPerfil(true)}>Meu perfil</button>
        <button className="min-h-11 rounded-button border-2 border-ink px-4 font-semibold" onClick={sair}>← Sair</button>
      </div>
      <header className="flex flex-col items-center gap-1 rounded-card bg-ocean p-6 text-center text-sand">
        <img src="/icon.svg" alt="" className="quica size-16" />
        <Logo className="text-5xl text-sand!" />
        <p className="font-display text-2xl">Todo ponto conta.</p>
        <p>Sua areia. Seu círculo. Seu ranking.</p>
      </header>
      {erro && <p role="alert" className="font-semibold text-loss">{erro}</p>}
      <h1 className="font-display text-[28px]">Seus círculos</h1>
      {!circulos ? <p>Carregando</p> : circulos.length === 0 ? <p className={cartao}>Você ainda não está em nenhum círculo. Crie um ou use um convite.</p> :
        <div className="grid gap-3 md:grid-cols-2">{circulos.map(c => (
          <button key={c.id} className={`${cartao} sobe text-left`} onClick={() => { setErro(""); setCirculo(c); }}>
            <span className="block font-display text-2xl">🏐 {c.nome}</span>
            <span className="text-sm text-muted">{c.papel === "ADMIN" ? "Você administra" : "Você participa"}</span>
            <span className={`mt-2 block w-fit rounded-button px-3 py-1 text-sm font-semibold ${c.ativo ? "bg-win text-surface" : "bg-background"}`}>{c.ativo ? "Temporada ativa" : "Sem temporada ativa"}</span>
          </button>))}</div>}
      <div className="grid gap-3 md:grid-cols-2">
        <div className={cartao}><Form acao="Criar círculo" campos={[["nome", "Nome do novo círculo", "text"]]}
          enviar={v => api("/circles", { nome: v.nome, permiteRegistroPorMembros: true }).then(listarCirculos)} /></div>
        <div className={cartao}><Form acao="Entrar com convite" campos={[["codigoConvite", "Código de convite", "text"]]}
          enviar={v => api("/circles/join", v).then(listarCirculos)} /></div>
      </div>
      <section className={cartao}>
        <h2 className="font-display text-xl">Como funciona</h2>
        <ol className="mt-2 list-decimal pl-5"><li>Crie um círculo e envie o convite.</li><li>Ative uma temporada.</li><li>Registre os jogos e acompanhe o ranking.</li></ol>
      </section>
    </main>
  );

  const convite = circulo.codigoConvite && <Convite nome={circulo.nome} codigo={circulo.codigoConvite} />;

  if (!ativa || !dados) return caixa(circulo.nome, !temporadas || ativa ? <>{botaoVoltar}<p>Carregando</p></> : <>
    {botaoVoltar}
    {convite}
    <p>Não há temporada ativa.</p>
    {circulo.papel === "ADMIN" && <>
      {temporadas.filter(t => t.status === "PLANEJADA").map(t => <button key={t.id} className={botao}
        onClick={() => api(`${base}/seasons/${t.id}/activate`, {}).then(listarTemporadas).catch(falhou)}>Ativar {t.nome}</button>)}
      <Form acao="Criar temporada" campos={[["nome", "Nome", "text"], ["dataInicio", "Início", "date"], ["dataFim", "Fim", "date"]]}
        enviar={v => api(`${base}/seasons`, v).then(listarTemporadas)} />
    </>}
  </>);

  return <>
    {convite && <div className="mx-auto w-full max-w-md p-4 pb-0">{convite}</div>}
    {erro && <p role="alert" className="px-4 text-loss">{erro}</p>}
    {children({ ...dados, atualizar: carregar, circulo: circulo.nome, voltar, registrar: async n => { await api(`${base}/seasons/${ativa.id}/matches`, n); await carregar(); } })}
  </>;
}
