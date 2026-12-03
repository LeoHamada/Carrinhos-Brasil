package br.unicamp.ic.mc322.race;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Binariza automaticamente a imagem de uma pista para isolar a área trafegável
 * (asfalto ou terra) usando limiarização de cor, maior componente conectado (BFS)
 * e fechamento morfológico. Também fornece a projeção exata entre coordenadas da
 * física e pixels da imagem, além de um overlay PNG destacando o traçado.
 *
 * @author Luís Gustavo
 */
public class MascaraPista {

    private static final int LARGURA = 400;
    private static final int ALTURA = 240;

    private final boolean[][] mascara;
    private final boolean ativa;
    private final double x0;
    private final double spanX;
    private final double y0;
    private final double spanY;
    private final double minU;
    private final double maxU;
    private final double minV;
    private final double maxV;
    private final byte[] overlayPng;

    private MascaraPista(boolean[][] mascara, boolean ativa,
            double x0, double spanX, double y0, double spanY,
            double minU, double maxU, double minV, double maxV,
            byte[] overlayPng) {
        this.mascara = mascara;
        this.ativa = ativa;
        this.x0 = x0;
        this.spanX = spanX;
        this.y0 = y0;
        this.spanY = spanY;
        this.minU = minU;
        this.maxU = maxU;
        this.minV = minV;
        this.maxV = maxV;
        this.overlayPng = overlayPng;
    }

    /**
     * Carrega e binariza a imagem de recurso informada para a pista fornecida.
     *
     * @param caminhoRecurso Caminho do recurso (ex.: {@code /imagens/pistas/pista_unicamp.jpg}).
     * @param pista          Pista cujos waypoints e tipo de terreno orientam a binarização.
     * @return Instância de {@link MascaraPista} (inativa caso a imagem não exista ou não alinhe).
     */
    public static MascaraPista gerar(String caminhoRecurso, Pista pista) {
        if (caminhoRecurso == null || pista == null || pista.getWaypoints().isEmpty()) {
            return inativa();
        }
        try (InputStream in = MascaraPista.class.getResourceAsStream(caminhoRecurso)) {
            if (in == null) {
                return inativa();
            }
            BufferedImage original = ImageIO.read(in);
            if (original == null) {
                return inativa();
            }

            // Redimensiona para grade fixa 400x240 para processamento rápido e uniforme
            BufferedImage img = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(original, 0, 0, LARGURA, ALTURA, null);
            g.dispose();

            // 1. Limiarização por cor conforme o terreno
            boolean[][] candidatos = new boolean[ALTURA][LARGURA];
            boolean[][] madeira = null;
            boolean terrenoTerra = (pista.getTipoTerreno() == TipoTerreno.TERRA);
            boolean terrenoFloresta = (pista.getTipoTerreno() == TipoTerreno.FLORESTA);
            if (terrenoFloresta) {
                madeira = new boolean[ALTURA][LARGURA];
            }
            for (int y = 0; y < ALTURA; y++) {
                for (int x = 0; x < LARGURA; x++) {
                    int rgb = img.getRGB(x, y);
                    int r = (rgb >> 16) & 0xFF;
                    int gr = (rgb >> 8) & 0xFF;
                    int b = rgb & 0xFF;
                    if (terrenoTerra) {
                        candidatos[y][x] = ehTerra(r, gr, b);
                    } else if (terrenoFloresta) {
                        candidatos[y][x] = ehAsfaltoFloresta(r, gr, b);
                        madeira[y][x] = ehPonteMadeira(r, gr, b);
                    } else {
                        candidatos[y][x] = ehAsfalto(r, gr, b);
                    }
                }
            }

            // 2. Na Floresta, limpa sombras finas e ruídos de arquibancada/boxes antes de unir às pontes
            boolean[][] base;
            if (terrenoFloresta) {
                boolean[][] asfaltoLimpo = dilatar(erodir(candidatos, 1), 1);
                boolean[][] madeiraFechada = erodir(dilatar(madeira, 1), 1);
                boolean[][] madeiraLimpa = dilatar(erodir(madeiraFechada, 2), 2);
                boolean[][] combinado = new boolean[ALTURA][LARGURA];
                for (int y = 0; y < ALTURA; y++) {
                    for (int x = 0; x < LARGURA; x++) {
                        combinado[y][x] = asfaltoLimpo[y][x] || madeiraLimpa[y][x];
                    }
                }
                base = erodir(dilatar(combinado, 2), 2);
            } else {
                base = candidatos;
            }

            // 3. Flood-fill (BFS) para isolar apenas o maior componente conectado (o circuito inteiro)
            boolean[][] circuito = maiorComponente(base);

            // 4. Fechamento morfológico: preenche a faixa tracejada e a linha quadriculada
            boolean[][] fechada = erodir(dilatar(circuito, 5), 4);

            // 5. Calcula área e bounding box da máscara binarizada
            int totalTrue = 0;
            int minC = LARGURA;
            int maxC = -1;
            int minL = ALTURA;
            int maxL = -1;
            for (int y = 0; y < ALTURA; y++) {
                for (int x = 0; x < LARGURA; x++) {
                    if (fechada[y][x]) {
                        totalTrue++;
                        if (x < minC) {
                            minC = x;
                        }
                        if (x > maxC) {
                            maxC = x;
                        }
                        if (y < minL) {
                            minL = y;
                        }
                        if (y > maxL) {
                            maxL = y;
                        }
                    }
                }
            }

            double fracao = (double) totalTrue / (LARGURA * ALTURA);
            if (fracao < 0.03 || fracao > 0.60 || maxC <= minC || maxL <= minL) {
                return inativa();
            }

            // Limites da linha central estimada (recua meia largura de pista a partir das bordas)
            double minU = Math.max(0.0, (double) minC / (LARGURA - 1) + 0.024);
            double maxU = Math.min(1.0, (double) maxC / (LARGURA - 1) - 0.024);
            double minV = Math.max(0.0, (double) minL / (ALTURA - 1) + 0.032);
            double maxV = Math.min(1.0, (double) maxL / (ALTURA - 1) - 0.032);

            // Limites dos waypoints da pista
            List<double[]> wps = pista.getWaypoints();
            double wx0 = Double.POSITIVE_INFINITY;
            double wx1 = Double.NEGATIVE_INFINITY;
            double wy0 = Double.POSITIVE_INFINITY;
            double wy1 = Double.NEGATIVE_INFINITY;
            for (double[] w : wps) {
                if (w[0] < wx0) {
                    wx0 = w[0];
                }
                if (w[0] > wx1) {
                    wx1 = w[0];
                }
                if (w[1] < wy0) {
                    wy0 = w[1];
                }
                if (w[1] > wy1) {
                    wy1 = w[1];
                }
            }
            double spanX = (wx1 - wx0) != 0.0 ? (wx1 - wx0) : 1.0;
            double spanY = (wy1 - wy0) != 0.0 ? (wy1 - wy0) : 1.0;

            MascaraPista candidata = new MascaraPista(
                    fechada, true, wx0, spanX, wy0, spanY,
                    minU, maxU, minV, maxV, gerarOverlayPng(fechada));

            // 5. Valida se os waypoints acompanham a área binarizada (>= 70%)
            int dentro = 0;
            for (double[] w : wps) {
                if (candidata.estaNaPista(w[0], w[1])) {
                    dentro++;
                }
            }
            double taxa = (double) dentro / wps.size();
            System.out.printf("MascaraPista [%s]: %.0f%% da imagem, %.0f%% dos waypoints na pista (%s)%n",
                    pista.getNome(), fracao * 100.0, taxa * 100.0, taxa >= 0.70 ? "ATIVA" : "INATIVA");

            return taxa >= 0.70 ? candidata : inativa();
        } catch (Exception e) {
            return inativa();
        }
    }

    private static MascaraPista inativa() {
        return new MascaraPista(null, false, 0, 1, 0, 1, 0, 1, 0, 1, new byte[0]);
    }

    private static boolean ehAsfalto(int r, int g, int b) {
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        return max >= 30 && max <= 132
                && (max - min) <= 44
                && b >= r - 5
                && (g - r) <= 18;
    }

    private static boolean ehTerra(int r, int g, int b) {
        return r >= 180 && g >= 115 && g <= 198 && b <= 125
                && (r - b) >= 75 && (r - g) >= 22 && (r - g) <= 95;
    }

    private static boolean ehAsfaltoFloresta(int r, int g, int b) {
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        return max >= 38 && max <= 108
                && (max - min) <= 34
                && (b - r) >= 5
                && (g - r) <= 14;
    }

    private static boolean ehPonteMadeira(int r, int g, int b) {
        return r >= 120 && r <= 220
                && g >= 60 && g <= 135
                && b >= 15 && b <= 75
                && (r - g) >= 38
                && (g - b) >= 25;
    }

    private static boolean[][] maiorComponente(boolean[][] src) {
        int[][] rotulo = new int[ALTURA][LARGURA];
        int melhorRotulo = 0;
        int maiorTamanho = 0;
        int rotuloAtual = 0;
        ArrayDeque<int[]> fila = new ArrayDeque<>();
        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        for (int y = 0; y < ALTURA; y++) {
            for (int x = 0; x < LARGURA; x++) {
                if (!src[y][x] || rotulo[y][x] != 0) {
                    continue;
                }
                rotuloAtual++;
                int tamanho = 0;
                rotulo[y][x] = rotuloAtual;
                fila.add(new int[] {x, y});
                while (!fila.isEmpty()) {
                    int[] p = fila.poll();
                    tamanho++;
                    for (int k = 0; k < 4; k++) {
                        int nx = p[0] + dx[k];
                        int ny = p[1] + dy[k];
                        if (nx >= 0 && nx < LARGURA && ny >= 0 && ny < ALTURA
                                && src[ny][nx] && rotulo[ny][nx] == 0) {
                            rotulo[ny][nx] = rotuloAtual;
                            fila.add(new int[] {nx, ny});
                        }
                    }
                }
                if (tamanho > maiorTamanho) {
                    maiorTamanho = tamanho;
                    melhorRotulo = rotuloAtual;
                }
            }
        }

        boolean[][] res = new boolean[ALTURA][LARGURA];
        if (melhorRotulo == 0) {
            return res;
        }
        for (int y = 0; y < ALTURA; y++) {
            for (int x = 0; x < LARGURA; x++) {
                res[y][x] = (rotulo[y][x] == melhorRotulo);
            }
        }
        return res;
    }

    private static boolean[][] dilatar(boolean[][] src, int r) {
        boolean[][] tmp = new boolean[ALTURA][LARGURA];
        for (int y = 0; y < ALTURA; y++) {
            int count = 0;
            for (int x = 0; x <= Math.min(r, LARGURA - 1); x++) {
                if (src[y][x]) {
                    count++;
                }
            }
            for (int x = 0; x < LARGURA; x++) {
                tmp[y][x] = count > 0;
                int sai = x - r;
                int entra = x + r + 1;
                if (sai >= 0 && src[y][sai]) {
                    count--;
                }
                if (entra < LARGURA && src[y][entra]) {
                    count++;
                }
            }
        }
        boolean[][] dst = new boolean[ALTURA][LARGURA];
        for (int x = 0; x < LARGURA; x++) {
            int count = 0;
            for (int y = 0; y <= Math.min(r, ALTURA - 1); y++) {
                if (tmp[y][x]) {
                    count++;
                }
            }
            for (int y = 0; y < ALTURA; y++) {
                dst[y][x] = count > 0;
                int sai = y - r;
                int entra = y + r + 1;
                if (sai >= 0 && tmp[sai][x]) {
                    count--;
                }
                if (entra < ALTURA && tmp[entra][x]) {
                    count++;
                }
            }
        }
        return dst;
    }

    private static boolean[][] erodir(boolean[][] src, int r) {
        int janela = 2 * r + 1;
        boolean[][] tmp = new boolean[ALTURA][LARGURA];
        for (int y = 0; y < ALTURA; y++) {
            int count = 0;
            for (int x = 0; x <= Math.min(r, LARGURA - 1); x++) {
                if (src[y][x]) {
                    count++;
                }
            }
            for (int x = 0; x < LARGURA; x++) {
                tmp[y][x] = (count == janela);
                int sai = x - r;
                int entra = x + r + 1;
                if (sai >= 0 && src[y][sai]) {
                    count--;
                }
                if (entra < LARGURA && src[y][entra]) {
                    count++;
                }
            }
        }
        boolean[][] dst = new boolean[ALTURA][LARGURA];
        for (int x = 0; x < LARGURA; x++) {
            int count = 0;
            for (int y = 0; y <= Math.min(r, ALTURA - 1); y++) {
                if (tmp[y][x]) {
                    count++;
                }
            }
            for (int y = 0; y < ALTURA; y++) {
                dst[y][x] = (count == janela);
                int sai = y - r;
                int entra = y + r + 1;
                if (sai >= 0 && tmp[sai][x]) {
                    count--;
                }
                if (entra < ALTURA && tmp[entra][x]) {
                    count++;
                }
            }
        }
        return dst;
    }

    private static byte[] gerarOverlayPng(boolean[][] mask) {
        BufferedImage out = new BufferedImage(LARGURA, ALTURA, BufferedImage.TYPE_INT_ARGB);
        int corPreenchimento = 0x2600E6FF; // ciano translúcido suave dentro da pista
        int corBorda = 0xE600F0FF;         // contorno ciano vivo nas bordas da pista
        for (int y = 0; y < ALTURA; y++) {
            for (int x = 0; x < LARGURA; x++) {
                if (!mask[y][x]) {
                    continue;
                }
                boolean borda = (x == 0 || y == 0 || x == LARGURA - 1 || y == ALTURA - 1)
                        || !mask[y - 1][x] || !mask[y + 1][x]
                        || !mask[y][x - 1] || !mask[y][x + 1];
                out.setRGB(x, y, borda ? corBorda : corPreenchimento);
            }
        }
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(out, "png", baos);
            return baos.toByteArray();
        } catch (Exception e) {
            return new byte[0];
        }
    }

    /**
     * Verifica se a coordenada de mundo {@code (x, y)} está sobre a área trafegável da pista.
     *
     * @param x Coordenada X no espaço da pista.
     * @param y Coordenada Y no espaço da pista.
     * @return {@code true} se estiver dentro da pista (ou se a máscara estiver inativa).
     */
    public boolean estaNaPista(double x, double y) {
        if (!ativa) {
            return true;
        }
        double u = minU + ((x - x0) / spanX) * (maxU - minU);
        double v = minV + ((y - y0) / spanY) * (maxV - minV);
        int col = (int) Math.round(u * (LARGURA - 1));
        int lin = (int) Math.round(v * (ALTURA - 1));
        if (col < 0 || col >= LARGURA || lin < 0 || lin >= ALTURA) {
            return false;
        }
        return mascara[lin][col];
    }

    /** @return {@code true} se a máscara binária foi gerada e validada com sucesso. */
    public boolean isAtiva() {
        return ativa;
    }

    /** @return limite esquerdo normalizado (0..1) dos waypoints sobre a imagem. */
    public double getMinU() {
        return minU;
    }

    /** @return limite direito normalizado (0..1) dos waypoints sobre a imagem. */
    public double getMaxU() {
        return maxU;
    }

    /** @return limite superior normalizado (0..1) dos waypoints sobre a imagem. */
    public double getMinV() {
        return minV;
    }

    /** @return limite inferior normalizado (0..1) dos waypoints sobre a imagem. */
    public double getMaxV() {
        return maxV;
    }

    /** @return imagem PNG transparente destacando o contorno da área trafegável. */
    public byte[] getOverlayPng() {
        return overlayPng;
    }
}