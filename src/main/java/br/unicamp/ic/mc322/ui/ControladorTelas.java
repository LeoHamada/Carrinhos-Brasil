package br.unicamp.ic.mc322.ui;

import br.unicamp.ic.mc322.exception.*;
import br.unicamp.ic.mc322.model.*;
import br.unicamp.ic.mc322.persistence.*;
import br.unicamp.ic.mc322.service.*;
import br.unicamp.ic.mc322.race.Corrida;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.*;
import java.util.*;

/**
 * Orquestrador da interface gráfica baseada em HTML. Sobe um servidor HTTP local
 * ({@code com.sun.net.httpserver}, incluso no JDK) para que o navegador atue como janela
 * da aplicação. Mantém o estado ativo do jogo ({@link Jogador}, {@link Configuracao},
 * {@link LojaAutoPecas}, {@link GerenciadorSave} e {@link Corrida}) e centraliza toda a
 * navegação entre telas.
 *
 * <p>Contrato com as telas (todas no pacote {@code ui}): cada tela possui o método
 * {@code exibir(ControladorTelas ctrl)}, responsável por montar a página HTML, e
 * {@code toString()}, que devolve o HTML gerado ao controlador. {@link TelaSelecaoMapa}
 * recebe o modo no construtor; as demais possuem construtor sem argumentos.</p>
 *
 * @author Felipe Araújo
 */
public class ControladorTelas {

    /** Identificador do modo de corrida campeonato. */
    public static final String MODO_CAMPEONATO = "CAMPEONATO";

    /** Identificador do modo de corrida treino. */
    public static final String MODO_TREINO = "TREINO";

    private static final int PORTA = 8080;
    private static final String DIRETORIO_SAVES = "saves";
    private static final String CAMINHO_CONFIG_BINARIO =
            DIRETORIO_SAVES + File.separator + "config.dat";

    private Jogador jogadorAtivo;
    private Configuracao configuracao;
    private LojaAutoPecas loja;
    private GerenciadorSave gerenciadorSave;
    private Corrida corridaAtual;

    private HttpServer servidor;
    private String paginaBase = "";
    private String aviso = "";
    private TelaSelecaoMapa telaSelecaoMapa;
    private TelaConfiguracoes telaConfiguracoes;
    private TelaCorrida telaCorrida;

    /**
    * Cria uma nova instância do controlador de telas.
    */
    public ControladorTelas() {
    }

    /**
     * Ponto de entrada da interface gráfica: inicializa serviços, carrega configurações,
     * inicia o servidor HTTP local e abre o menu principal no navegador padrão.
     *
     * @throws IllegalStateException Se não for possível abrir a porta HTTP configurada.
     */
    public void iniciarAplicacao() {
        loja = new LojaAutoPecas();
        gerenciadorSave = new GerenciadorSave(DIRETORIO_SAVES, CAMINHO_CONFIG_BINARIO);
        configuracao = carregarConfiguracaoOuPadrao();
        try {
            servidor = HttpServer.create(new InetSocketAddress("localhost", PORTA), 0);
        } catch (BindException e) {
            try {
                servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            } catch (IOException ex) {
                throw new IllegalStateException("Não foi possível abrir uma porta HTTP livre: " + ex.getMessage(), ex);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível abrir a porta " + PORTA + ": " + e.getMessage(), e);
        }
        servidor.createContext("/", this::atender);
        servidor.start();
        abrirMenuPrincipal();

        int portaReal = servidor.getAddress().getPort();
        String url = "http://localhost:" + portaReal + "/";
        System.out.println("Carrinhos Brasil rodando em " + url);
        try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (Exception e) {
            // sem navegador padrão: o jogador abre o endereço impresso acima
        }
    }

    private Configuracao carregarConfiguracaoOuPadrao() {
        try {
            return gerenciadorSave.carregarConfigBinario();
        } catch (PersistenciaException e) {
            return new Configuracao();
        }
    }

    // -------------------------------------------------------------- navegação

    /**
     * Salva o progresso do jogador ativo, encerra qualquer corrida em andamento
     * e exibe a tela de menu principal.
     */
    public void abrirMenuPrincipal() {
        salvarProgressoAtual();
        corridaAtual = null;
        TelaMenuPrincipal tela = new TelaMenuPrincipal();
        tela.exibir(this);
        trocarConteudo(tela.toString());
    }

    /**
     * Exibe a tela de seleção de mapa para o modo de corrida especificado.
     *
     * @param modo Modo de corrida ({@link #MODO_CAMPEONATO} ou {@link #MODO_TREINO}).
     * @throws IllegalArgumentException Se o modo informado for desconhecido.
     */
    public void abrirSelecaoMapa(String modo) {
        if (!MODO_CAMPEONATO.equalsIgnoreCase(modo) && !MODO_TREINO.equalsIgnoreCase(modo)) {
            throw new IllegalArgumentException("Modo de corrida inválido: " + modo);
        }
        if (!exigirJogador()) {
            return;
        }
        corridaAtual = null;
        telaSelecaoMapa = new TelaSelecaoMapa(modo.toUpperCase(Locale.ROOT));
        telaSelecaoMapa.exibir(this);
        trocarConteudo(telaSelecaoMapa.toString());
    }

    /**
     * Exibe a tela da garagem caso haja um perfil de jogador selecionado.
     */
    public void abrirGaragem() {
        if (!exigirJogador()) {
            return;
        }
        corridaAtual = null;
        TelaGaragem tela = new TelaGaragem();
        tela.exibir(this);
        trocarConteudo(tela.toString());
    }

    /**
     * Exibe a tela da loja de auto peças caso haja um perfil de jogador selecionado.
     */
    public void abrirAutoPecas() {
        if (!exigirJogador()) {
            return;
        }
        corridaAtual = null;
        TelaAutoPecas tela = new TelaAutoPecas();
        tela.exibir(this);
        trocarConteudo(tela.toString());
    }

    /**
     * Exibe a tela de configurações de áudio, HUD e controles.
     */
    public void abrirConfiguracoes() {
        corridaAtual = null;
        telaConfiguracoes = new TelaConfiguracoes();
        telaConfiguracoes.exibir(this);
        trocarConteudo(telaConfiguracoes.toString());
    }

    /**
     * Inicia a corrida montada pela {@link TelaSelecaoMapa} ({@code CorridaCampeonato} ou
     * {@code CorridaTreino}). Se o veículo do jogador possuir alguma peça quebrada,
     * redireciona o jogador para a garagem para realizar o reparo.
     *
     * @param corrida Instância da corrida a ser iniciada.
     * @throws IllegalArgumentException Se a corrida fornecida for nula.
     */
    public void iniciarTelaCorrida(Corrida corrida) {
        if (corrida == null) {
            throw new IllegalArgumentException("A corrida não pode ser nula.");
        }
        if (!exigirJogador()) {
            return;
        }
        corrida.getPista().carregarMascara(TelaCorrida.imagemDaPista(corrida.getPista().getTipoTerreno()));
        try {
            corrida.iniciarCorrida();
        } catch (PecaQuebradaException e) {
            avisar("Seu carro tem peça quebrada. Repare na Garagem ou faça um Treino para juntar moedas.");
            abrirGaragem();
            return;
        } catch (Exception e) {
            avisar("Não foi possível iniciar a corrida: " + e.getMessage());
            abrirMenuPrincipal();
            return;
        }
        corridaAtual = corrida;
        telaCorrida = new TelaCorrida();
        telaCorrida.exibir(this);
        trocarConteudo(telaCorrida.toString());
    }

    /**
     * Salva o perfil ativo e as configurações em disco e encerra o servidor local.
     * Em caso de erro de persistência, exibe opções para retornar ao menu ou sair sem salvar.
     */
    public void salvarESair() {
        try {
            if (jogadorAtivo != null) {
                gerenciadorSave.salvarJogadorTexto(jogadorAtivo);
            }
            gerenciadorSave.salvarConfigBinario(configuracao);
        } catch (PersistenciaException e) {
            trocarConteudo(pagina("Falha ao salvar",
                    "<p>Não foi possível salvar o progresso:</p><pre>" + escapar(e.getMessage()) + "</pre>"
                            + "<a class='b' href='/acao?a=sairforcado'>Sair mesmo assim</a>"
                            + "<a class='b' href='/acao?a=menu'>Voltar ao menu</a>"));
            return;
        }
        encerrar();
    }

    // ----------------------------------------------------- estado (para telas)

    /**
     * Retorna o jogador atualmente selecionado.
     *
     * @return Jogador ativo, ou {@code null} se nenhum perfil tiver sido carregado.
     */
    public Jogador getJogadorAtivo() {
        return jogadorAtivo;
    }

    /**
     * Define o jogador ativo na sessão atual.
     *
     * @param jogador Perfil de jogador a ser ativado.
     */
    public void setJogadorAtivo(Jogador jogador) {
        this.jogadorAtivo = jogador;
        if (jogador != null) {
            Veiculo v = jogador.getVeiculoAtivo();
            jogador.adicionarComponente(v.getCarroceria());
            jogador.adicionarComponente(v.getMotor());
            jogador.adicionarComponente(v.getRoda());
            jogador.adicionarComponente(v.getSuspensao());
        }
    }

    /**
     * Retorna as configurações atuais da aplicação.
     *
     * @return Objeto de {@link Configuracao} ativo.
     */
    public Configuracao getConfiguracao() {
        return configuracao;
    }

    /**
     * Retorna a instância da loja de auto peças utilizada na aplicação.
     *
     * @return Instância de {@link LojaAutoPecas}.
     */
    public LojaAutoPecas getLoja() {
        return loja;
    }

    /**
     * Retorna o gerenciador responsável pela persistência de perfis e configurações.
     *
     * @return Instância de {@link GerenciadorSave}.
     */
    public GerenciadorSave getGerenciadorSave() {
        return gerenciadorSave;
    }

    /**
     * Retorna a corrida em execução no momento.
     *
     * @return Instância da {@link Corrida} atual, ou {@code null} fora da {@link TelaCorrida}.
     */
    public Corrida getCorridaAtual() {
        return corridaAtual;
    }

    // ------------------------------------------------- apoio HTML (para telas)

    /**
     * Envolve o conteúdo HTML fornecido em um documento completo com estilização padrão da aplicação.
     *
     * @param titulo Título da página exibido na aba e no cabeçalho.
     * @param corpo  Conteúdo HTML do corpo da página.
     * @return Documento HTML completo.
     */
    static String pagina(String titulo, String corpo) {
        return "<!DOCTYPE html><html lang='pt-BR'><head><meta charset='UTF-8'><title>"
                + escapar(titulo) + " - Carrinhos Brasil</title><style>"
                + "*{box-sizing:border-box}"
                + "body{font-family:'Segoe UI',system-ui,sans-serif;background:radial-gradient(circle at top,#242b38,#12151c);color:#f3f5f8;max-width:1080px;margin:0 auto;padding:1.25rem;min-height:100vh}"
                + "h1{text-align:center;text-transform:uppercase;letter-spacing:2px;color:#00e639;text-shadow:3px 3px 0 #000;margin:.4rem 0 1.2rem}"
                + "h2{margin-top:0;color:#38b6ff;text-shadow:2px 2px 0 #000}"
                + "a.b,button:not(.sp-btn):not(.sp-ui){display:inline-block;position:relative;min-width:54px;text-align:center;"
                + "background:linear-gradient(180deg,#52ff62 0%,#52ff62 18%,#12d92c 18%,#12d92c 80%,#008c1a 80%,#008c1a 100%);"
                + "color:#fff;font-family:'Consolas','Courier New',monospace;font-weight:900;letter-spacing:.4px;"
                + "border:0;border-radius:0;padding:.45rem 1.05rem;margin:.45rem .5rem;text-decoration:none;cursor:pointer;font-size:.98rem;"
                + "text-shadow:2px 0 0 #000,-2px 0 0 #000,0 2px 0 #000,0 -2px 0 #000,2px 2px 0 #000,-1px -1px 0 #000,1px -1px 0 #000,-1px 1px 0 #000;"
                + "box-shadow:-6px 0 0 -3px #12d92c,6px 0 0 -3px #12d92c,0 -3px 0 0 #000,0 3px 0 0 #000,-3px 0 0 0 #000,3px 0 0 0 #000,-9px 0 0 -3px #000,9px 0 0 -3px #000;"
                + "transition:transform .08s}"
                + "a.b.btn-reparar{background:linear-gradient(180deg,#ffea61 0%,#ffea61 18%,#f5b800 18%,#f5b800 80%,#b87d00 80%,#b87d00 100%);"
                + "box-shadow:-6px 0 0 -3px #f5b800,6px 0 0 -3px #f5b800,0 -3px 0 0 #000,0 3px 0 0 #000,-3px 0 0 0 #000,3px 0 0 0 #000,-9px 0 0 -3px #000,9px 0 0 -3px #000}"
                + "a.b:hover,button:not(.sp-btn):not(.sp-ui):hover{"
                + "background:linear-gradient(180deg,#6ce0ff 0%,#6ce0ff 18%,#00a2ff 18%,#00a2ff 80%,#0062bd 80%,#0062bd 100%);"
                + "box-shadow:-6px 0 0 -3px #00a2ff,6px 0 0 -3px #00a2ff,0 -3px 0 0 #000,0 3px 0 0 #000,-3px 0 0 0 #000,3px 0 0 0 #000,-9px 0 0 -3px #000,9px 0 0 -3px #000;"
                + "transform:translateY(-1px)}"
                + "a.b:active,button:not(.sp-btn):not(.sp-ui):active{transform:translateY(2px)}"
                + ".sp-btn{display:inline-block;width:226px;height:48px;background-image:url('/ui/sprite_botoes.png');"
                + "background-size:452px 301px;background-repeat:no-repeat;background-color:transparent;text-indent:-9999px;"
                + "overflow:hidden;border:0;box-shadow:none;padding:0;margin:.2rem;cursor:pointer;"
                + "image-rendering:pixelated;transition:transform .08s;vertical-align:middle}"
                + ".sp-btn:hover{transform:scale(1.04)}"
                + ".sp-btn:active{transform:scale(0.98)}"
                + ".sp-criar{background-position:0 -12px}.sp-criar:hover{background-position:-226px -12px}"
                + ".sp-jogar{background-position:0 -69px}.sp-jogar:hover{background-position:-226px -69px}"
                + ".sp-carregar{background-position:0 -126px}.sp-carregar:hover{background-position:-226px -126px}"
                + ".sp-config{background-position:0 -184px}.sp-config:hover{background-position:-226px -184px}"
                + ".sp-sair{background-position:0 -241px}.sp-sair:hover{background-position:-226px -241px}"
                + ".sp-ui{display:inline-block;background-repeat:no-repeat;background-color:transparent;text-indent:-9999px;"
                + "overflow:hidden;border:0;box-shadow:none;padding:0;margin:.2rem;cursor:pointer;text-decoration:none;"
                + "image-rendering:pixelated;transition:transform .08s,filter .12s;vertical-align:middle}"
                + ".sp-ui:hover{transform:scale(1.04)}"
                + ".sp-ui:active{transform:scale(0.98)}"
                + ".sp-voltar{width:106px;height:47px;background-image:url('/ui/sprite_garagem.png');background-size:600px 400px;background-position:-9px -331px}"
                + ".sp-voltar:hover{background-position:-117px -331px}"
                + ".sp-salvar{width:108px;height:48px;background-image:url('/ui/sprite_config.png');background-size:900px 600px;background-position:-10px -194px}"
                + ".sp-salvar:hover{background-position:-121px -194px}"
                + ".sp-padrao{width:190px;height:48px;background-image:url('/ui/sprite_config.png');background-size:900px 600px;background-position:-230px -194px}"
                + ".sp-padrao:hover{filter:hue-rotate(85deg) saturate(1.15)}"
                + ".sp-comprar{width:118px;height:40px;background-image:url('/ui/sprite_autopecas.png');background-size:750px 500px;background-position:-531px -136px}"
                + ".sp-comprar:hover{filter:brightness(1.12)}"
                + ".sp-melhorar{width:126px;height:42px;background-image:url('/ui/sprite_autopecas.png');background-size:750px 500px;background-position:-302px -80px}"
                + ".sp-melhorar:hover{background-position:-430px -80px}"
                + "table{border-collapse:collapse;width:100%}td,th{border-bottom:1px solid #353d4d;padding:.55rem .5rem;text-align:left;vertical-align:middle}"
                + "th{color:#9fb2cc;font-size:.9rem;text-transform:uppercase}"
                + ".caixa{background:rgba(28,33,44,.92);border:2px solid #000;padding:1.1rem 1.25rem;border-radius:14px;margin:1rem 0;box-shadow:0 6px 0 rgba(0,0,0,.55)}"
                + ".aviso{background:#9e2626;border:2px solid #000;padding:.7rem 1rem;border-radius:10px;margin-bottom:1rem;font-weight:600;box-shadow:0 4px 0 #000}"
                + "input,select{padding:.45rem .65rem;font-size:1rem;background:#141821;color:#fff;border:2px solid #3c4659;border-radius:8px}"
                + ".acoes-linha{display:flex;flex-wrap:wrap;align-items:center;gap:.8rem;margin-top:.8rem}"
                + ".custo-tag{font-weight:700;color:#ffd000;white-space:nowrap}"
                + "</style></head><body><!--AVISO--><h1>" + escapar(titulo) + "</h1>" + corpo + "<!--AUDIO--></body></html>";
    }

    /**
     * Escapa caracteres especiais de HTML para exibição segura em páginas.
     *
     * @param texto Texto original.
     * @return Texto escapado, ou string vazia se {@code texto} for {@code null}.
     */
    static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /**
     * Codifica um texto em formato URL (UTF-8) para uso seguro em parâmetros de consulta.
     *
     * @param texto Texto a ser codificado.
     * @return String codificada para URL.
     */
    static String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }

    // --------------------------------------------------------------- internos

    private void trocarConteudo(String html) {
        paginaBase = html;
    }

    private void salvarProgressoAtual() {
        if (jogadorAtivo == null) {
            return;
        }
        try {
            gerenciadorSave.salvarJogadorTexto(jogadorAtivo);
        } catch (PersistenciaException e) {
            avisar("Não foi possível salvar o progresso automaticamente: " + e.getMessage());
        }
    }

    private boolean exigirJogador() {
        if (jogadorAtivo != null) {
            return true;
        }
        avisar("Selecione ou crie um perfil no menu principal antes de continuar.");
        return false;
    }

    /** Mostra o aviso como faixa vermelha no topo da próxima página exibida. */
    private void avisar(String mensagem) {
        aviso = mensagem;
    }

    private void encerrar() {
        trocarConteudo(pagina("Até logo", "<p>Progresso salvo. Você já pode fechar esta aba.</p>"));
        new Thread(() -> {
            try {
                Thread.sleep(800);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            servidor.stop(0);
            System.exit(0);
        }).start();
    }

    private Jogador criarJogador(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe um nome para o perfil.");
        }
        Carroceria carroceria = new Carroceria("Carroceria Fusca 1300", "Fusca", 100, 1, 800.0);
        Motor motor = new Motor("Motor Boxer 1300", 46, 120, 1, 110.0);
        Roda roda = new Roda("Roda Pingão Aro 13", "Urbano", 13, 80, 1);
        Suspensao suspensao = new Suspensao("Suspensão Original", 1.0, 90, 1);

        Jogador novoJogador = new Jogador(nome.trim(), new Veiculo(carroceria, motor, roda, suspensao));
        garantirPecasNoInventario(novoJogador);
        return novoJogador;
    }

    private void garantirPecasNoInventario(Jogador jogador) {
        if (jogador == null || jogador.getVeiculoAtivo() == null) {
            return;
        }
        Veiculo v = jogador.getVeiculoAtivo();
        jogador.adicionarComponente(v.getCarroceria());
        jogador.adicionarComponente(v.getMotor());
        jogador.adicionarComponente(v.getRoda());
        jogador.adicionarComponente(v.getSuspensao());
    }

    // ------------------------------------------------------------------- HTTP

    private synchronized void atender(HttpExchange troca) throws IOException {
        String caminho = troca.getRequestURI().getPath();
        Map<String, String> p = lerParametros(troca.getRequestURI().getRawQuery());

        if (caminho.startsWith("/imagens/") || caminho.startsWith("/ui/") || caminho.startsWith("/audio/")) {
            servirRecurso(troca, caminho);
            return;
        }

        if ("/mascara".equals(caminho)) {
            byte[] png = (corridaAtual != null) ? corridaAtual.getPista().getOverlayMascaraPng() : new byte[0];
            if (png.length == 0) {
                troca.sendResponseHeaders(404, -1);
                troca.close();
                return;
            }
            troca.getResponseHeaders().set("Content-Type", "image/png");
            troca.sendResponseHeaders(200, png.length);
            try (OutputStream saida = troca.getResponseBody()) {
                saida.write(png);
            }
            return;
        }
        
        if ("/acao".equals(caminho)) {
            try {
                executarAcao(p);
            } catch (Exception e) {
                avisar("Falha: " + e.getMessage());
            }
            troca.getResponseHeaders().set("Location", "/");
            troca.sendResponseHeaders(303, -1);
            troca.close();
            return;
        }

        String tipo = "text/html; charset=utf-8";
        String resposta;
        if ("/tick".equals(caminho)) {
            tipo = "application/json; charset=utf-8";
            resposta = avancarCorrida(p);
        } else {
            String faixa = aviso.isEmpty() ? "" : "<div class='aviso'>" + escapar(aviso) + "</div>";
            aviso = "";
            resposta = paginaBase.replace("<!--AVISO-->", faixa)
                    .replace("<!--AUDIO-->", gerarPlayerMusica());
        }
        byte[] corpo = resposta.getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().set("Content-Type", tipo);
        troca.sendResponseHeaders(200, corpo.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(corpo);
        }
    }

    private void servirRecurso(HttpExchange troca, String caminho) throws IOException {
        if (caminho.contains("..")) {
            troca.sendResponseHeaders(403, -1);
            troca.close();
            return;
        }
        String caminhoReal = caminho;
        InputStream in = getClass().getResourceAsStream(caminhoReal);
        if (in == null && caminho.startsWith("/audio/") && caminho.endsWith(".mp3")) {
            for (String ext : new String[] {".mpeg", ".wav", ".ogg"}) {
                String tentativa = caminho.substring(0, caminho.length() - 4) + ext;
                in = getClass().getResourceAsStream(tentativa);
                if (in != null) {
                    caminhoReal = tentativa;
                    break;
                }
            }
        }
        if (in == null) {
            troca.sendResponseHeaders(404, -1);
            troca.close();
            return;
        }
        byte[] bytes;
        try (InputStream stream = in) {
            bytes = stream.readAllBytes();
        }
        String lower = caminhoReal.toLowerCase(Locale.ROOT);
        String mime;
        if (lower.endsWith(".png")) {
            mime = "image/png";
        } else if (lower.endsWith(".mp3") || lower.endsWith(".mpeg")) {
            mime = "audio/mpeg";
        } else if (lower.endsWith(".wav")) {
            mime = "audio/wav";
        } else if (lower.endsWith(".ogg")) {
            mime = "audio/ogg";
        } else {
            mime = "image/jpeg";
        }
        troca.getResponseHeaders().set("Content-Type", mime);
        troca.getResponseHeaders().set("Accept-Ranges", "bytes");
        String range = troca.getRequestHeaders().getFirst("Range");
        if (range != null && range.startsWith("bytes=") && bytes.length > 0) {
            try {
                String[] partes = range.substring(6).split("-", 2);
                int inicio = partes[0].isEmpty() ? 0 : Integer.parseInt(partes[0]);
                int fim = (partes.length > 1 && !partes[1].isEmpty())
                        ? Math.min(Integer.parseInt(partes[1]), bytes.length - 1)
                        : bytes.length - 1;
                if (inicio >= 0 && inicio <= fim && inicio < bytes.length) {
                    int tamanho = fim - inicio + 1;
                    troca.getResponseHeaders().set("Content-Range",
                            "bytes " + inicio + "-" + fim + "/" + bytes.length);
                    troca.sendResponseHeaders(206, tamanho);
                    try (OutputStream saida = troca.getResponseBody()) {
                        saida.write(bytes, inicio, tamanho);
                    }
                    return;
                }
            } catch (NumberFormatException ignored) {
                // segue para envio completo (200 OK)
            }
        }
        troca.sendResponseHeaders(200, bytes.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(bytes);
        }
    }

    private String gerarPlayerMusica() {
        if (paginaBase.contains("<title>Até logo")) {
            return "";
        }
        double volMusica = (configuracao != null) ? configuracao.getVolumeMusica() : 0.5;
        return String.format(Locale.ROOT,
                "<audio id='bgm-jogo' src='/audio/musica.mp3' loop preload='auto'></audio>"
                + "<script>(function(){"
                + "var bgm=document.getElementById('bgm-jogo');"
                + "if(!bgm)return;"
                + "bgm.volume=%.3f;"
                + "var salvo=Number(sessionStorage.getItem('bgmTime')||'0');"
                + "function tentarTocar(){"
                + "if(bgm.volume<=0){bgm.pause();return;}"
                + "if(salvo>0&&bgm.readyState>=1&&Math.abs(bgm.currentTime-salvo)>0.5){try{bgm.currentTime=salvo;}catch(e){}}"
                + "var p=bgm.play();if(p&&p.catch){p.catch(function(){});}"
                + "}"
                + "bgm.addEventListener('loadedmetadata',function(){"
                + "if(salvo>0&&bgm.duration&&salvo<bgm.duration){try{bgm.currentTime=salvo;}catch(e){}}"
                + "tentarTocar();"
                + "});"
                + "bgm.addEventListener('timeupdate',function(){"
                + "if(!bgm.paused){sessionStorage.setItem('bgmTime',String(bgm.currentTime));}"
                + "});"
                + "window.addEventListener('beforeunload',function(){"
                + "if(!bgm.paused){sessionStorage.setItem('bgmTime',String(bgm.currentTime));}"
                + "});"
                + "function desbloquear(){tentarTocar();document.removeEventListener('click',desbloquear);document.removeEventListener('keydown',desbloquear);}"
                + "document.addEventListener('click',desbloquear);"
                + "document.addEventListener('keydown',desbloquear);"
                + "tentarTocar();"
                + "})();</script>",
                volMusica);
    }

    private String avancarCorrida(Map<String, String> p) {
        if (corridaAtual == null) {
            return "{\"emAndamento\":false,\"tempo\":0,\"volta\":0,\"voltasTotal\":0,\"vel\":0,\"carros\":[]}";
        }
        corridaAtual.aplicarComandoJogador("1".equals(p.get("acel")), "1".equals(p.get("freio")),
                Integer.parseInt(p.getOrDefault("dir", "0")));
        corridaAtual.atualizarFisica(0.05);

        int voltaJogador = corridaAtual.getVoltasCompletas().getOrDefault(jogadorAtivo, 0);
        double velJogador = corridaAtual.getVelocidades().getOrDefault(jogadorAtivo, 0.0);
        int voltasTotal = corridaAtual.getPista().getNumeroVoltas();

        StringBuilder json = new StringBuilder();
        json.append(String.format(Locale.ROOT,
                "{\"tempo\":%.2f,\"emAndamento\":%b,\"volta\":%d,\"voltasTotal\":%d,\"vel\":%.1f,\"carros\":[",
                corridaAtual.getTempoDecorrido(),
                corridaAtual.isEmAndamento(),
                voltaJogador,
                voltasTotal,
                velJogador));

        Map<Piloto, Double> xs = corridaAtual.getPosicoesX();
        Map<Piloto, Double> ys = corridaAtual.getPosicoesY();
        Map<Piloto, Double> angs = corridaAtual.getAngulos();

        boolean primeiro = true;
        for (Piloto piloto : corridaAtual.getPilotos()) {
            if (!primeiro) {
                json.append(',');
            }
            primeiro = false;
            double x = xs.getOrDefault(piloto, 0.0);
            double y = ys.getOrDefault(piloto, 0.0);
            double ang = angs.getOrDefault(piloto, 0.0);
            String sprite = spriteDoVeiculo(piloto.getVeiculoAtivo());
            boolean ehJogador = (piloto == jogadorAtivo);

            json.append(String.format(Locale.ROOT,
                    "{\"nome\":\"%s\",\"x\":%.2f,\"y\":%.2f,\"ang\":%.4f,\"sprite\":\"%s\",\"jogador\":%b}",
                    escaparJson(piloto.getNome()), x, y, ang, sprite, ehJogador));
        }
        json.append("]}");
        return json.toString();
    }

    private String spriteDoVeiculo(Veiculo veiculo) {
        if (veiculo == null || veiculo.getCarroceria() == null) {
            return "/imagens/carros/fusca_sprite.png";
        }
        String modelo = veiculo.getCarroceria().getModeloBrasileiro();
        if (modelo == null || modelo.isBlank()) {
            modelo = veiculo.getCarroceria().getNome();
        }
        String m = modelo.toLowerCase(Locale.ROOT);
        if (m.contains("uno")) {
            return "/imagens/carros/uno_sprite.png";
        }
        if (m.contains("gol")) {
            return "/imagens/carros/gol_sprite.png";
        }
        if (m.contains("bras")) {
            return "/imagens/carros/brasilia_sprite.png";
        }
        if (m.contains("gurgel")) {
            return "/imagens/carros/gurgel_sprite.png";
        }
        if (m.contains("opala")) {
            return "/imagens/carros/opala_sprite.png";
        }
        if (m.contains("troller")) {
            return "/imagens/carros/troller_sprite.png";
        }
        return "/imagens/carros/fusca_sprite.png";
    }

    private static String escaparJson(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    
    private void executarAcao(Map<String, String> p) {
        switch (p.getOrDefault("a", "")) {
            case "menu":
                abrirMenuPrincipal();
                break;
            case "perfil":
                Jogador carregado = gerenciadorSave.carregarJogadorTexto(p.get("nome"));
                garantirPecasNoInventario(carregado);
                setJogadorAtivo(carregado);
                abrirMenuPrincipal();
                break;
            case "novoperfil":
                setJogadorAtivo(criarJogador(p.get("nome")));
                abrirMenuPrincipal();
                break;
            case "mapa":
                abrirSelecaoMapa(p.get("modo"));
                break;
            case "largar":
                if (telaSelecaoMapa == null) {
                    throw new IllegalStateException("Escolha o modo de corrida primeiro.");
                }
                iniciarTelaCorrida(telaSelecaoMapa.montarCorrida(p.get("pista"), p.get("bots"), p.get("dif")));
                break;
            case "garagem":
                abrirGaragem();
                break;
            case "equipar":
                jogadorAtivo.equiparComponente(componenteDoInventario(p));
                abrirGaragem();
                break;
            case "reparar":
                jogadorAtivo.repararComponente(componenteDoInventario(p));
                abrirGaragem();
                break;
            case "autopecas":
                abrirAutoPecas();
                break;
            case "comprar":
                loja.comprarComponente(jogadorAtivo,
                        loja.listarDisponiveis().get(Integer.parseInt(p.get("i"))));
                abrirAutoPecas();
                break;
            case "melhorar":
                loja.comprarMelhoria(jogadorAtivo, componenteDoInventario(p));
                abrirAutoPecas();
                break;
            case "config":
                abrirConfiguracoes();
                break;
            case "tecla":
                telaConfiguracoes.capturarNovaTecla(p.get("acao"), p.get("tecla"));
                abrirConfiguracoes();
                break;
            case "volume":
                configuracao.setVolumeMusica(Double.parseDouble(p.get("musica")) / 100.0);
                configuracao.setVolumeEfeitos(Double.parseDouble(p.get("efeitos")) / 100.0);
                configuracao.setExibirVelocimetro(p.containsKey("vel"));
                abrirConfiguracoes();
                break;
            case "padrao":
                configuracao.restaurarPadrao();
                abrirConfiguracoes();
                break;
            case "finalizar":
                if (corridaAtual == null || telaCorrida == null) {
                    abrirMenuPrincipal();
                    break;
                }
                telaCorrida.exibirResultadoFinal(corridaAtual.finalizarCorrida());
                trocarConteudo(telaCorrida.toString());
                break;
            case "sair":
                salvarESair();
                break;
            case "sairforcado":
                encerrar();
                break;
            default:
                throw new IllegalArgumentException("Ação desconhecida.");
        }
    }

    private Componente componenteDoInventario(Map<String, String> p) {
        return jogadorAtivo.getInventarioComponentes().get(Integer.parseInt(p.get("i")));
    }

    private Map<String, String> lerParametros(String consulta) {
        Map<String, String> mapa = new HashMap<>();
        if (consulta == null || consulta.isEmpty()) {
            return mapa;
        }
        for (String par : consulta.split("&")) {
            String[] kv = par.split("=", 2);
            mapa.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return mapa;
    }
}