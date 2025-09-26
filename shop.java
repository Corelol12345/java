import java.util.Scanner;

// Marco Aurélio de Oliveira Guimarães - RA: 10426798

public class shop {

    // Catálogo de produtos
    static int[] idsProdutos = new int[5];
    static String[] nomesProdutos = new String[5];
    static double[] precosProdutos = new double[5];
    static int[] estoquesProdutos = new int[5];

    // Venda atual
    static int[] vendaAtualIds = new int[20];
    static int[] vendaAtualQuantidades = new int[20];
    static int vendaAtualCount = 0;

    // Histórico de vendas
    static int[] historicoIdsPedidos = new int[50];
    static double[] historicoValoresPedidos = new double[50];
    static int[][] historicoItensVendidos = new int[200][3];
    static int historicoPedidosCount = 0;
    static int historicoItensCount = 0;

    static int proximoIdPedido = 1001;
    static boolean baseInicializada = false;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("\n==== MACKSHOP ====");
            System.out.println("1. Inicializar base");
            System.out.println("2. Exibir catálogo");
            System.out.println("3. Adicionar item à venda");
            System.out.println("4. Ver resumo da venda");
            System.out.println("5. Finalizar venda");
            System.out.println("6. Ver histórico de vendas");
            System.out.println("7. Buscar venda específica");
            System.out.println("8. (Admin) Repor estoque");
            System.out.println("9. (Admin) Relatório estoque baixo");
            System.out.println("0. Sair");
            System.out.print("Escolha: ");
            opcao = sc.nextInt();

            switch (opcao) {
                case 1:
                    inicializarBase();
                    break;
                case 2:
                    if (checkBase()) exibirCatalogo();
                    break;
                case 3:
                    if (checkBase()) adicionarItemVenda(sc);
                    break;
                case 4:
                    if (checkBase()) resumoVenda();
                    break;
                case 5:
                    if (checkBase()) finalizarVenda();
                    break;
                case 6:
                    if (checkBase()) verHistorico();
                    break;
                case 7:
                    if (checkBase()) buscarVenda(sc);
                    break;
                case 8:
                    if (checkBase()) reporEstoque(sc);
                    break;
                case 9:
                    if (checkBase()) relatorioEstoqueBaixo();
                    break;
                case 0:
                    System.out.println("Encerrando...");
                    break;
                default:
                    System.out.println("Opção inválida!");
                    break;
            }
        } while (opcao != 0);
    }

    // Inicializar produtos
    static void inicializarBase() {
        idsProdutos = new int[]{101, 203, 401, 501, 601};
        nomesProdutos = new String[]{"Mouse Gamer", "Teclado Mecânico", "Headset 7.1", "Monitor 24\"", "Cadeira Gamer"};
        precosProdutos = new double[]{150.0, 350.0, 420.5, 899.9, 1200.0};
        estoquesProdutos = new int[]{10, 5, 3, 2, 4};

        baseInicializada = true;
        vendaAtualCount = 0;
        historicoPedidosCount = 0;
        historicoItensCount = 0;
        proximoIdPedido = 1001;

        System.out.println("Base inicializada com sucesso!");
    }

    // Verificar se base foi inicializada
    static boolean checkBase() {
        if (!baseInicializada) {
            System.out.println("ERRO: Inicialize a base primeiro!");
            return false;
        }
        return true;
    }

    // Exibir catálogo
    static void exibirCatalogo() {
        System.out.println("\nCATÁLOGO DE PRODUTOS:");
        for (int i = 0; i < idsProdutos.length; i++) {
            if (estoquesProdutos[i] > 0) {
                System.out.printf("ID: %d | %s | R$ %.2f | Estoque: %d\n",
                        idsProdutos[i], nomesProdutos[i], precosProdutos[i], estoquesProdutos[i]);
            }
        }
    }

    // Adicionar item à venda
    static void adicionarItemVenda(Scanner sc) {
        System.out.print("Digite o ID do produto: ");
        int id = sc.nextInt();
        System.out.print("Digite a quantidade: ");
        int qtd = sc.nextInt();

        int index = buscarProduto(id);
        if (index == -1) {
            System.out.println("Produto não encontrado!");
            return;
        }
        if (estoquesProdutos[index] < qtd) {
            System.out.println("Estoque insuficiente!");
            return;
        }

        vendaAtualIds[vendaAtualCount] = id;
        vendaAtualQuantidades[vendaAtualCount] = qtd;
        vendaAtualCount++;

        System.out.println("Produto adicionado à venda!");
    }

    // Resumo da venda atual
    static void resumoVenda() {
        System.out.println("\nRESUMO DA VENDA:");
        double total = 0;
        for (int i = 0; i < vendaAtualCount; i++) {
            int index = buscarProduto(vendaAtualIds[i]);
            double subtotal = precosProdutos[index] * vendaAtualQuantidades[i];
            total += subtotal;
            System.out.printf("%s | Qtd: %d | Unit: R$ %.2f | Subtotal: R$ %.2f\n",
                    nomesProdutos[index], vendaAtualQuantidades[i], precosProdutos[index], subtotal);
        }
        System.out.printf("TOTAL: R$ %.2f\n", total);
    }

    // Finalizar venda
    static void finalizarVenda() {
        if (vendaAtualCount == 0) {
            System.out.println("Nenhum item na venda!");
            return;
        }

        double total = 0;
        for (int i = 0; i < vendaAtualCount; i++) {
            int index = buscarProduto(vendaAtualIds[i]);
            double subtotal = precosProdutos[index] * vendaAtualQuantidades[i];
            total += subtotal;

            estoquesProdutos[index] -= vendaAtualQuantidades[i];

            historicoItensVendidos[historicoItensCount][0] = proximoIdPedido; // ID do pedido
            historicoItensVendidos[historicoItensCount][1] = vendaAtualIds[i]; // Quantidade da Venda
            historicoItensVendidos[historicoItensCount][2] = vendaAtualQuantidades[i]; // Valor Total da Venda
            historicoItensCount++;
        }

        historicoIdsPedidos[historicoPedidosCount] = proximoIdPedido;
        historicoValoresPedidos[historicoPedidosCount] = total;
        historicoPedidosCount++;

        imprimirNotaFiscal(proximoIdPedido, total);
        proximoIdPedido++;

        vendaAtualCount = 0; // limpa venda
    }

    // Ver histórico de vendas
    static void verHistorico() {
        System.out.println("\nHISTÓRICO DE VENDAS:");
        for (int i = 0; i < historicoPedidosCount; i++) {
            System.out.printf("Pedido ID: %d | Valor Total: R$ %.2f\n",
                    historicoIdsPedidos[i], historicoValoresPedidos[i]);
        }
    }

    // Buscar venda específica
    static void buscarVenda(Scanner sc) {
        System.out.print("Digite o ID do pedido: ");
        int pedido = sc.nextInt();
        double total = 0;
        System.out.println("\nITENS DO PEDIDO " + pedido + ":");
        for (int i = 0; i < historicoItensCount; i++) {
            if (historicoItensVendidos[i][0] == pedido) {
                int prodId = historicoItensVendidos[i][1];
                int qtd = historicoItensVendidos[i][2];
                int index = buscarProduto(prodId);
                double subtotal = qtd * precosProdutos[index];
                total += subtotal;
                System.out.printf("%s | Qtd: %d | Unit: R$ %.2f | Subtotal: R$ %.2f\n",
                        nomesProdutos[index], qtd, precosProdutos[index], subtotal);
            }
        }
        System.out.printf("TOTAL: R$ %.2f\n", total);
    }

    // Repor estoque
    static void reporEstoque(Scanner sc) {
        System.out.print("Digite o ID do produto: ");
        int id = sc.nextInt();
        System.out.print("Digite a quantidade a repor: ");
        int qtd = sc.nextInt();

        int index = buscarProduto(id);
        if (index == -1) {
            System.out.println("Produto não encontrado!");
            return;
        }
        estoquesProdutos[index] += qtd;
        System.out.println("Estoque atualizado!");
    }

    // Relatório de estoque baixo
    static void relatorioEstoqueBaixo() {
        System.out.println("\nPRODUTOS COM ESTOQUE BAIXO (< 10):");
        for (int i = 0; i < idsProdutos.length; i++) {
            if (estoquesProdutos[i] < 10) {
                System.out.printf("ID: %d | %s | Estoque: %d\n",
                        idsProdutos[i], nomesProdutos[i], estoquesProdutos[i]);
            }
        }
    }

    // Nota fiscal
    static void imprimirNotaFiscal(int pedidoId, double total) {
        System.out.println("*********************************************************************************************");
        System.out.println("*                                     MACKSHOP                                              *");
        System.out.println("*                               CNPJ: 12.345.678/0001-99                                    *");
        System.out.println("*********************************************************************************************");
        System.out.println("*                         NOTA FISCAL - VENDA AO CONSUMIDOR                                 *");
        System.out.printf("* Pedido ID: %-80d*\n", pedidoId);

        // Data e hora da emissão
        java.time.LocalDateTime agora = java.time.LocalDateTime.now();
        String dataHora = agora.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        System.out.printf("* Data de Emissão: %-73s*\n", dataHora);

        System.out.println("*********************************************************************************************");
        System.out.println("* # | ID   | DESCRIÇÃO           | QTD | VL. UNIT.   | VL. TOTAL                            *");
        System.out.println("---------------------------------------------------------------------------------------------");

        double subtotal = 0;
        for (int i = 0; i < vendaAtualCount; i++) {
            int index = buscarProduto(vendaAtualIds[i]);
            int qtd = vendaAtualQuantidades[i];
            double vlUnit = precosProdutos[index];
            double vlTotal = qtd * vlUnit;
            subtotal += vlTotal;

            System.out.printf("* %-2d| %-4d| %-20s| %-4d| R$ %-9.2f| R$ %-10.2f                 *\n",
                    (i + 1), vendaAtualIds[i], nomesProdutos[index], qtd, vlUnit, vlTotal);
        }

        System.out.println("----------------------------------------------------------------------------------------------");
        System.out.printf ("* SUBTOTAL %-90sR$ %-10.2f*\n", "", subtotal                                                   );
        System.out.printf ("* TOTAL    %-90sR$ %-10.2f*\n", "", total                                                      );
        System.out.println("**********************************************************************************************");
        System.out.println("*                OBRIGADO PELA PREFERÊNCIA! VOLTE SEMPRE!                                    *");
        System.out.println("**********************************************************************************************");
    }

    // Busca produto por ID
    static int buscarProduto(int id) {
        for (int i = 0; i < idsProdutos.length; i++) {
            if (idsProdutos[i] == id) return i;
        }
        return -1;
    }
}
