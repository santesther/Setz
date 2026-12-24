import { useEffect, useState, type FormEvent, type ReactNode } from "react";
import { Logo } from "./Logo";
import { Moldura, type Pagina } from "./Moldura";
import { api, sair } from "./api";
import { ESPORTES, type Esporte, type Linha, type Partida } from "./rules";

// o convite do link sobrevive ao login e ao cadastro
const CONVITE = "setz-convite";
const doLink = new URLSearchParams(location.search).get("convite");
if (doLink) { sessionStorage.setItem(CONVITE, doLink); history.replaceState(null, "", location.pathname); }

export type Atleta = { userId: number; nome: string };
export type Nova = { dataJogo: string; timeA: number[]; timeB: number[]; placarA: number; placarB: number };
export type Dados = { atletas: Atleta[]; partidas: Partida[]; duplas: Linha[]; individuais: Linha[];
  reis?: string; lavada?: Partida; circulo: string; topo: ReactNode; esporte: Esporte; voltar: () => void;
  eu: { id: number; nome: string; email: string; dataNascimento: string; alturaCm: number }; atualizar: () => Promise<void>; registrar: (n: Nova) => Promise<void> };

const campo = "h-11 w-full rounded-button border-2 border-ink/20 bg-surface px-2";
const botao = "h-13 rounded-button bg-primary px-4 font-semibold text-ocean";
const linha = (e: any): Linha => ({ id: e.id, nome: e.nome, v: e.vitorias, d: e.derrotas, saldo: e.saldo,
  aprov: Math.round(e.aproveitamento), seq: e.sequenciaAtual + (e.sequenciaTipo === "VITORIA" ? "V" : "D") });
const jogo = (m: any): Partida => ({ id: m.id, data: m.dataJogo,
  a: m.duplaA.split(" / "), b: m.duplaB.split(" / "), pa: m.placarA, pb: m.placarB });

/** 161 → "1,61": só dígitos, no máximo três. */
const metros = (v: string) => { const d = v.replace(/\D/g, "").slice(0, 3); return d.length > 1 ? `${d[0]},${d.slice(1)}` : d; };
const centimetros = (v: string) => Number(v.replace(/\D/g, ""));

/** Hoje, ou a data já salva quando ela é anterior. */
const minimo = (salva?: string) => { const hoje = new Date().toLocaleDateString("sv-SE"); return salva && salva < hoje ? salva : hoje; };

/** Mensagem do próprio app no lugar do balão padrão do navegador. */
function problema(form: HTMLFormElement) {
  for (const el of Array.from(form.elements) as HTMLInputElement[]) {
    if (!el.name || el.validity.valid) continue;
    const rotulo = el.closest("label")?.firstChild?.textContent ?? "este campo";
    if (el.validity.valueMissing) return `Preencha o campo "${rotulo}".`;
    if (el.type === "email") return "Digite um e-mail válido, como nome@exemplo.com.";
    if (el.validity.rangeUnderflow) return `Em "${rotulo}", escolha uma data a partir de hoje.`;
    if (el.inputMode === "numeric") return "Digite os três números da altura, como 1,61.";
    return `Confira o campo "${rotulo}".`;
  }
  const valor = (n: string) => (form.elements.namedItem(n) as HTMLInputElement | null)?.value;
  const inicio = valor("dataInicio"), fim = valor("dataFim"), nova = valor("novaSenha"), senha = valor("senha") ?? nova;
  if (inicio && fim && fim < inicio) return "A data final não pode ser anterior à data de início. Escolha uma data final igual ou posterior.";
  if (senha && senha.length < 8 && (nova !== undefined || valor("nome") !== undefined)) return "A senha precisa ter pelo menos 8 caracteres.";
  return "";
}

export function Form({ campos, acao, enviar }: { campos: [string, string, string, string?][]; acao: string; enviar: (v: Record<string, string>) => Promise<unknown> }) {
  const [erro, setErro] = useState("");
  const [ok, setOk] = useState(false);
  const submit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault(); setErro(""); setOk(false);
    const form = e.currentTarget;
    const falta = problema(form);
    if (falta) return setErro(falta);
    try {
      await enviar(Object.fromEntries(new FormData(form)) as Record<string, string>);
      setOk(true); if (campos.some(c => c[2] === "password")) form.reset();
    }
    catch (x) { setErro((x as Error).message); }
  };
  return (
      <form noValidate onSubmit={submit} className="flex flex-col gap-2">
        {campos.map(([nome, rotulo, tipo, valor]) => <label key={nome} className="text-sm font-semibold">{rotulo}{tipo === "esporte"
            ? <select name={nome} className={`${campo} mt-2 block`}>{Object.entries(ESPORTES).filter(([, e]) => !e.oculto).map(([id, e]) => <option key={id} value={id}>{e.icone} {e.nome}</option>)}</select>
            : <input name={nome} defaultValue={valor} required className={campo}
                     {...(tipo === "altura"
                         ? { type: "text", inputMode: "numeric" as const, placeholder: "1,61", pattern: "\\d,\\d\\d", title: "Digite os três números da altura, como 1,61",
                           onInput: (e: FormEvent<HTMLInputElement>) => { e.currentTarget.value = metros(e.currentTarget.value); } }

                         : { type: tipo, min: nome === "dataInicio" || nome === "dataFim" ? minimo(valor) : undefined })} />}</label>)}
        <button className={botao}>{acao}</button>
        {erro && <p role="alert" className="font-semibold text-loss">{erro}</p>}
        {ok && acao.startsWith("Salvar") && <p role="status" className="font-semibold text-win">Alterações salvas.</p>}
      </form>
  );
}

function Convite({ nome, codigo }: { nome: string; codigo: string }) {
  const [copiado, setCopiado] = useState(false);
  const compartilhar = async () => {
    const url = `${location.origin}/?convite=${codigo}`;
    const text = `Entre no meu círculo "${nome}" no Setz`;
    if (navigator.share) return navigator.share({ title: "Setz", text, url }).catch(() => {});
    try { await navigator.clipboard.writeText(`${text}: ${url}`); setCopiado(true); setTimeout(() => setCopiado(false), 2000); }
    catch { window.prompt("Copie o convite:", `${text}: ${url}`); }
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

function Confirmar({ titulo, texto, acao, digitar, fechar, confirmar }: {
  titulo: string; texto: string; acao: string; digitar?: string; fechar: () => void; confirmar: () => void }) {
  const [digitado, setDigitado] = useState("");
  return (
      <dialog ref={d => { if (d && !d.open) d.showModal(); }} onClose={fechar} aria-labelledby="confirmar-titulo"
              className="m-auto w-[calc(100%-2rem)] max-w-sm rounded-card border-2 border-ink/20 bg-surface p-5 text-ink">
        <h2 id="confirmar-titulo" className="font-display text-2xl">{titulo}</h2>
        <p className="my-3">{texto}</p>
        {digitar && <label className="mb-3 block text-sm font-semibold">Digite "{digitar}" para confirmar
          <input className={campo} value={digitado} onChange={e => setDigitado(e.target.value)} /></label>}
        <div className="grid grid-cols-2 gap-2">
          <button className="min-h-13 rounded-button border-2 border-ink font-semibold" onClick={fechar}>Cancelar</button>
          <button className="min-h-13 rounded-button bg-loss font-semibold text-surface disabled:opacity-40"
                  disabled={!!digitar && digitado.trim() !== digitar.trim()} onClick={() => { fechar(); confirmar(); }}>{acao}</button>
        </div>
      </dialog>
  );
}

function Gerenciar({ circulo, temporadas, voltar, mudou, recarregar, apagou }: {
  circulo: any; temporadas: any[]; voltar: () => void; mudou: (c: any) => void; recarregar: () => Promise<void>; apagou: () => void }) {
  const [erro, setErro] = useState("");
  const [pergunta, setPergunta] = useState<Omit<Parameters<typeof Confirmar>[0], "fechar">>();
  const base = `/circles/${circulo.id}`;
  const cartao = "rounded-card border-2 border-ink/20 bg-surface p-4";
  const contorno = "min-h-13 rounded-button border-2 px-4 font-semibold";
  const falhou = (e: Error) => setErro(e.message);
  const situacao = () => { api(`${base}/status`, { ativo: !circulo.ativo }, "PUT").then(mudou).catch(falhou); };
  const alternar = () => !circulo.ativo ? situacao() : setPergunta({ titulo: "Desativar círculo?",
    texto: "Ele não aceitará novas partidas nem novos membros. Você pode reativar depois.", acao: "Desativar", confirmar: situacao });
  const apagar = () => setPergunta({ titulo: "Apagar círculo?", texto: "É definitivo e remove as partidas e o ranking.",
    acao: "Apagar", digitar: circulo.nome, confirmar: () => { api(base, undefined, "DELETE").then(apagou).catch(falhou); } });
  const apagarPeriodo = (t: any) => setPergunta({ titulo: "Apagar período?", texto: `O período "${t.nome}" ainda não tem partidas.`,
    acao: "Apagar", confirmar: () => { api(`${base}/seasons/${t.id}`, undefined, "DELETE").then(recarregar).catch(falhou); } });
  return (
      <main className="mx-auto flex min-h-dvh w-full max-w-md flex-col gap-4 p-4">
        <div className="flex items-center gap-3">
          <button aria-label="Voltar" className="grid size-11 place-items-center rounded-button border-2 border-ink text-2xl" onClick={voltar}>←</button>
          <h1 className="font-display text-[28px]">Gerenciar círculo</h1>
        </div>
        {erro && <p role="alert" className="font-semibold text-loss">{erro}</p>}
        <section className={cartao}><Form acao="Salvar título" campos={[["nome", "Título do círculo", "text", circulo.nome]]}
                                          enviar={v => api(base, v, "PUT").then(mudou)} /></section>
        {temporadas.filter(t => t.status !== "ENCERRADA").map(t => (
            <section key={t.id} className={cartao}><h2 className="mb-2 font-display text-xl">Período: {t.nome} <span className="text-sm text-muted">({t.status === "ATIVA" ? "ativo" : "planejado"})</span></h2>
              <Form acao="Salvar período" campos={[["nome", "Nome", "text", t.nome], ["dataInicio", "Início", "date", t.dataInicio], ["dataFim", "Fim", "date", t.dataFim]]}
                    enviar={v => api(`${base}/seasons/${t.id}`, v, "PUT").then(recarregar)} />
              {t.status === "PLANEJADA" && <button className="mt-2 min-h-11 w-full font-semibold text-loss underline" onClick={() => apagarPeriodo(t)}>Apagar período</button>}
            </section>))}
        {pergunta && <Confirmar {...pergunta} fechar={() => setPergunta(undefined)} />}
        <button className={`${contorno} border-ink`} onClick={alternar}>{circulo.ativo ? "Desativar círculo" : "Reativar círculo"}</button>
        <button className={`${contorno} border-loss text-loss`} onClick={apagar}>Apagar círculo</button>
      </main>
  );
}

export function Conta({ children }: { children: (d: Dados) => ReactNode }) {
  const [logado, setLogado] = useState(!!localStorage.getItem("token"));
  const [novo, setNovo] = useState(false);
  const [circulos, setCirculos] = useState<any[]>();
  const [circulo, setCirculo] = useState<any>();
  const [temporadas, setTemporadas] = useState<any[]>();
  const [dados, setDados] = useState<Omit<Dados, "registrar" | "circulo" | "topo" | "esporte" | "voltar" | "atualizar">>();
  const [erro, setErro] = useState("");
  const [pagina, setPagina] = useState<Pagina>(sessionStorage.getItem(CONVITE) ? "circulos" : "inicio");
  const [gerenciando, setGerenciando] = useState(false);
  const [convidado, setConvidado] = useState(sessionStorage.getItem(CONVITE) ?? "");
  const falhou = (e: Error) => setErro(e.message);
  const ativa = temporadas?.find(t => t.status === "ATIVA");
  const base = `/circles/${circulo?.id}`;

  const listarCirculos = async () => {
    const lista: any[] = await api("/circles");
    setCirculos(await Promise.all(lista.map(async c => ({ ...c,
      temporadaAtiva: (await api(`/circles/${c.id}/seasons`)).some((t: any) => t.status === "ATIVA") }))));
  };
  const ir = (p: Pagina) => { voltar(); setPagina(p); };
  const voltar = () => {
    setPagina("circulos"); setGerenciando(false); setCirculo(undefined); setTemporadas(undefined); setDados(undefined); setErro(""); location.hash = "";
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
      </main>
  );

  if (!logado) return (
      <main className="flex min-h-dvh flex-col items-center justify-center gap-6 overflow-hidden p-4">
        <header className="flex flex-col items-center gap-2 text-center">
          <span className="quica text-4xl" aria-hidden="true">🏐</span>
          <Logo className="raio text-7xl md:text-8xl" />
          <p className="sobe font-display text-2xl">Todo ponto conta.</p>
          <p className="sobe">Sua areia. Seu círculo. Seu ranking.</p>
          {convidado && <p className="font-semibold">Você recebeu um convite. Entre ou crie sua conta.</p>}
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

  const tela = (): ReactNode => {
    const cartao = "rounded-card border-2 border-ink/20 bg-surface p-4";
    if (!circulo && pagina === "perfil") return <MeuPerfil voltar={() => setPagina("inicio")} />;
    if (!circulo && pagina === "inicio") return (
        <main className="mx-auto flex w-full max-w-3xl flex-col gap-4 p-4">
          <header className="flex flex-col items-center gap-1 rounded-card bg-ocean p-6 text-center text-sand">
            <img src="/icon.svg" alt="" className="quica size-16" />
            <Logo className="text-5xl text-sand!" />
            <p className="font-display text-2xl">Todo ponto conta.</p>
            <p>Sua areia. Seu círculo. Seu ranking.</p>
          </header>
          {erro && <p role="alert" className="font-semibold text-loss">{erro}</p>}
          <button className={botao} onClick={() => setPagina("circulos")}>Ver meus círculos{circulos ? ` (${circulos.length})` : ""}</button>
          <section className={cartao}>
            <h2 className="font-display text-xl">Como funciona</h2>
            <ol className="mt-2 list-decimal pl-5"><li>Crie um círculo e envie o convite.</li><li>Defina o período da temporada.</li><li>Registre os jogos e acompanhe o ranking.</li></ol>
          </section>
        </main>
    );
    if (!circulo) return (
        <main className="mx-auto flex w-full max-w-3xl flex-col gap-4 p-4">
          <div className="flex items-center gap-3">
            <button aria-label="Voltar" className="grid size-11 place-items-center rounded-button border-2 border-ink text-2xl" onClick={() => setPagina("inicio")}>←</button>
            <h1 className="font-display text-[28px]">Seus círculos</h1>
          </div>
          {erro && <p role="alert" className="font-semibold text-loss">{erro}</p>}
          {convidado && <div className={cartao}><h2 className="mb-2 font-display text-xl">Você foi convidado</h2>
            <Form acao="Entrar no círculo" campos={[["codigoConvite", "Código de convite", "text", convidado]]}
                  enviar={async v => { await api("/circles/join", v); sessionStorage.removeItem(CONVITE); setConvidado(""); await listarCirculos(); }} /></div>}
          {!circulos ? <p>Carregando</p> : circulos.length === 0 ? <p className={cartao}>Você ainda não está em nenhum círculo. Crie um ou use um convite.</p> :
              <div className="grid gap-3 md:grid-cols-2">{circulos.map(c => (
                  <button key={c.id} className={`${cartao} sobe text-left`} onClick={() => { setErro(""); setCirculo(c); }}>
                    <span className="block font-display text-2xl">{ESPORTES[c.esporte as Esporte].icone} {c.nome}</span>
                    <span className="text-sm text-muted">{ESPORTES[c.esporte as Esporte].nome}. {c.papel === "ADMIN" ? "Você administra" : "Você participa"}</span>
                    <span className={`mt-2 block w-fit rounded-button px-3 py-1 text-sm font-semibold ${c.ativo && c.temporadaAtiva ? "bg-win text-surface" : "bg-background"}`}>{!c.ativo ? "Desativado" : c.temporadaAtiva ? "Temporada ativa" : "Sem temporada ativa"}</span>
                  </button>))}</div>}
          <div className="grid gap-3 md:grid-cols-2">
            <div className={cartao}><Form acao="Criar círculo" campos={[["esporte", "Esporte", "esporte"], ["nome", "Nome do novo círculo", "text"]]}
                                          enviar={v => api("/circles", { ...v, permiteRegistroPorMembros: true }).then(listarCirculos)} /></div>
            <div className={cartao}><Form acao="Entrar com convite" campos={[["codigoConvite", "Código de convite", "text"]]}
                                          enviar={v => api("/circles/join", v).then(listarCirculos)} /></div>
          </div>
        </main>
    );

    const botaoGerenciar = circulo.papel === "ADMIN" && <button className="min-h-11 rounded-button border-2 border-ink px-4 font-semibold" onClick={() => setGerenciando(true)}>Gerenciar círculo</button>;
    if (gerenciando && temporadas) return <Gerenciar circulo={circulo} temporadas={temporadas} voltar={() => setGerenciando(false)}
                                                     mudou={c => setCirculo({ ...circulo, ...c })} recarregar={listarTemporadas} apagou={voltar} />;
    const aviso = !circulo.ativo && <p className="rounded-card border-2 border-loss p-3 font-semibold text-loss">Círculo desativado: não aceita novas partidas.</p>;
    const convite = circulo.codigoConvite && <Convite nome={circulo.nome} codigo={circulo.codigoConvite} />;

    if (!ativa || !dados) return caixa(circulo.nome, !temporadas || ativa ? <>{botaoVoltar}<p>Carregando</p></> : <>
      {botaoVoltar}
      {botaoGerenciar}
      {aviso}
      {convite}
      <p>Não há temporada ativa.</p>
      {temporadas.filter(t => t.status === "PLANEJADA").map(t => <p key={t.id} className="rounded-card border-2 border-ink/20 bg-surface p-4">
        <strong>{t.nome}</strong> começa em {t.dataInicio.split("-").reverse().join("/")} e será ativado automaticamente.</p>)}
      {circulo.papel === "ADMIN" && <>
        {!temporadas.some(t => t.status !== "ENCERRADA") && <Form acao="Criar temporada" campos={[["nome", "Nome", "text"], ["dataInicio", "Início", "date"], ["dataFim", "Fim", "date"]]}
                                                                  enviar={v => api(`${base}/seasons`, v).then(listarTemporadas)} />}
      </>}
    </>);

    return <>
      {children({ ...dados, atualizar: carregar, circulo: circulo.nome, topo: <>{botaoGerenciar}{aviso}{convite}{erro && <p role="alert" className="text-loss">{erro}</p>}</>, esporte: circulo.esporte, voltar, registrar: async n => { await api(`${base}/seasons/${ativa.id}/matches`, n); await carregar(); } })}
    </>;
  };

  return <Moldura atual={circulo ? "circulos" : pagina} ir={ir}>{tela()}</Moldura>;
}