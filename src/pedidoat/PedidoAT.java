/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package pedidoat;

import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.parsers.ParserConfigurationException;

/**
 *
 * @author Utilizador
 */
public class PedidoAT {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            SoapDialog soapDialog = new SoapDialog();
            soapDialog.setVisible(true);
            System.out.println("Para ajuda como executar escrever \"java -jar PedidoAT.jar -ajuda");
        } else if (args.length > 0) {
            if (args[0].contains("-ajuda")) {
                System.out.println("---------------------------------------Utilização-------------------------------------------------\n"
                        + "Método de Utilização com Janela de Parametros:\n"
                        + "Comando:\"java -jar PedidosAT.jar -design\"\n"
                        + "\n"
                        + "Método de Teste de Data/Hora:\n"
                        + "Comando:\"java -jar PedidosAT.jar -timestamp\"\n"
                        + "\n"
                        + "Método de Comunicação de Séries:\n"
                        + "Comando:\"java -jar PedidosAT.jar -series -ajuda\"\n"
                        + "\n"
                        + "Método de Utilização por Parametros (Sem Janela):\n"
                        + "Comando:\"java -jar PedidosAT.jar [UTILIZADOR] [PASSWORD] [TESTE] [TIPO] [CAMINHO_CHAVE_PUBLICA_AT] [CAMINHO_CHAVE_PRIVADA] [PASSWORD_CHAVE_PRIVADA] [CAMINHO_XML_BODY] [OUTPUT_XML] [USAR_OAL] [ADIAR_HORA] [ADIANTAR_HORA]\"\n"
                        + "\n"
                        + "[UTILIZADOR]                 --> Utilizador AT\n"
                        + "\n"
                        + "[PASSWORD]                   --> Password AT\n"
                        + "\n"
                        + "[TESTE]                      --> Ambiente de Teste   0=false; 1=true;\n"
                        + "\n"
                        + "[TIPO]                       --> de 0 a 14\n"
                        + "[TIPO]=0                     --> Comunicação IRC\n"
                        + "[TIPO]=1                     --> Comunicação IES\n"
                        + "[TIPO]=2                     --> Comunicação IVA\n"
                        + "[TIPO]=3                     --> Comunicação IVA Periodico\n"
                        + "[TIPO]=4                     --> Comunicação Arrendamento\n"
                        + "[TIPO]=5                     --> Comunicação Faturas\n"
                        + "[TIPO]=6                     --> Comunicação Guias Transporte\n"
                        + "[TIPO]=7                     --> Submissão de Comunicação e-TaxFree\n"
                        + "[TIPO]=8                     --> Anulação de Comunicação e-TaxFree\n"
                        + "[TIPO]=9                     --> Submissão de Comunicação e-TaxFree de Contigência\n"
                        + "[TIPO]=10                    --> Submissão de Certificação Realizada Noutro pais da UE\n"
                        + "[TIPO]=11                    --> Submissão de Certificação Mediante Aposição de Visto pela AT\n"
                        + "[TIPO]=12                    --> Consulta de Comunicação e-TaxFree\n"
                        + "[TIPO]=13                    --> Pesquisa Comunicações e-TaxFree\n"
                        + "[TIPO]=14                    --> Consulta de Montante Exato a Restibuir ao Viajante\n"
                        + "\n"
                        + "[CAMINHO_CHAVE_PUBLICA_AT]   --> Caminho Absoluto para o certificado da chave publica fornecida pela AT\n"
                        + "\n"
                        + "[CAMINHO_CHAVE_PRIVADA]      --> Caminho Absoluto para o certificado da chave privada gerada\n"
                        + "\n"
                        + "[PASSWORD_CHAVE_PRIVADA]     --> Password da chave privada\n"
                        + "\n"
                        + "[CAMINHO_XML]                --> Caminho Absoluto para o ficheiro xml com o <S:Body> para o pedido SOAP\n"
                        + "\n"
                        + "[OUTPUT_XML]                 --> Caminho Absoluto para o destino do ficheiro RespostaAT.xml\n"
                        + "\n"
                        + "[USAR_OAL]                   --> Usar Timestamp OAL  0=false; 1=true;\n"
                        + "\n"
                        + "[ADIAR_HORA]                 --> Adiar Hora          0=false; 1=true;\n"
                        + "\n"
                        + "[ADIANTAR_HORA]              --> Adiantar Hora       0=false; 1=true;\n"
                        + "\n"
                        + "Obs: Inserir parametros sem [ ]\n"
                        + "\n"
                        + "---------------------------------------Formato XML--------------------------------------------------\n"
                        + "<!--Inicio do documento-->\n"
                        + "<S:Body>\n"
                        + "    <TAGS do Documento pretendido>\n"
                        + "    </TAGS do Documento pretendido>\n"
                        + "</S:Body>\n"
                        + "<!--Fim do documento-->\n"
                        + "\n"
                        + "--------------------------------Certificados Necessários--------------------------------------------\n"
                        + "CAT2020.jks                  --> Chave Publica da AT para Ambiente de Produção\n"
                        + "CAT2020_testes.jks           --> Chave Publica da AT para Ambiente de Testes (Opcional)\n"
                        + "194755932.pfx                --> Chave Privada Para Ambiente de Produção (Opcional para servidor de produção)\n"
                        + "TesteWebServices.pfx         --> Chave Privada Para Ambiente de Testes (Opcional para servidor de testes)\n"
                        + "Password Certificado         --> Password da Chave Privada"
                        + "\n"
                        + "Exemplo:\n"
                        + "java -jar PedidoAT.jar 123456789/1 password 0 6 C:\\Users\\Utilizador\\Desktop\\CAT2020.jks C:\\Users\\Utilizador\\Desktop\\194755932.pfx PASSWORD_CHAVE_PRIVADA C:\\Users\\Utilizador\\Desktop\\body.xml C:\\Users\\Utilizador\\Desktop 0 0 0");
            } else if (args[0].contains("-design")) {
                SoapDialog soapDialog = new SoapDialog();
                soapDialog.setVisible(true);
            } else if (args[0].contains("-timestamp")) {
                try {
                    System.out.println("Timestamp do OAL: " + SoapDialog.getHora(false,false));
                    System.out.println("Timestamp do PC: " + SoapDialog.getTimestamp(false, false));
                } catch (Exception ex) {
                    Logger.getLogger(PedidoAT.class.getName()).log(Level.SEVERE, null, ex);
                }
            } else if (args[0].equals("-series")) {
                switch (args[1]) {
                    case "-regista": {
                        try {
                            SeriesDialog.DadosAcesso dadosAcesso = new SeriesDialog.DadosAcesso(args[2], args[3], args[4], args[5], args[6], args[7], args.length > 14 ? args[14] : "null");
                            SeriesDialog.RegistaSeries registaSeries = new SeriesDialog.RegistaSeries(args[8], args[9], "", args[10], Integer.parseInt(args[11]), args[12], args[13], "PI");
                            SeriesDialog.enviaPedido(SeriesDialog.PEDIDO_REGISTA, dadosAcesso, registaSeries);
                        } catch (ParserConfigurationException ex) {
                            Logger.getLogger(PedidoAT.class.getName()).log(Level.SEVERE, null, ex);
                            System.exit(0);
                        }
                        break;
                    }
                    case "-consulta": {
                        try {
                            SeriesDialog.DadosAcesso dadosAcesso = new SeriesDialog.DadosAcesso(args[2], args[3], args[4], args[5], args[6], args[7], args.length > 17 ? args[17] : "null");
                            SeriesDialog.ConsultaSeries consultaSeries = new SeriesDialog.ConsultaSeries(args[8], args[9], args[10], args[11], args[12], args[13], args[14], args[15], args[16]);
                            SeriesDialog.enviaPedido(SeriesDialog.PEDIDO_CONSULTA, dadosAcesso, consultaSeries);
                        } catch (ParserConfigurationException ex) {
                            Logger.getLogger(PedidoAT.class.getName()).log(Level.SEVERE, null, ex);
                            System.exit(0);
                        }
                        break;
                    }
                    case "-finaliza": {
                        try {
                            SeriesDialog.DadosAcesso dadosAcesso = new SeriesDialog.DadosAcesso(args[2], args[3], args[4], args[5], args[6], args[7], args.length > 13 ? args[13] : "null");
                            String classeDoc = SeriesDialog.retornaClasseDoc(args[9]);
                            SeriesDialog.FinalizaSerie finalizaSerie = new SeriesDialog.FinalizaSerie(args[8], classeDoc, args[9], args[10], Integer.parseInt(args[11]), args[12]);
                            SeriesDialog.enviaPedido(SeriesDialog.PEDIDO_FINALIZA, dadosAcesso, finalizaSerie);
                        } catch (ParserConfigurationException ex) {
                            Logger.getLogger(PedidoAT.class.getName()).log(Level.SEVERE, null, ex);
                            System.exit(0);
                        }
                        break;
                    }
                    case "-anula": {
                        try {
                            SeriesDialog.DadosAcesso dadosAcesso = new SeriesDialog.DadosAcesso(args[2], args[3], args[4], args[5], args[6], args[7], args.length > 11 ? args[11] : "null");
                            String classeDoc = SeriesDialog.retornaClasseDoc(args[9]);
                            SeriesDialog.AnulaSeries anulaSeries = new SeriesDialog.AnulaSeries(args[8], classeDoc, args[9], args[10], "ER", true);
                            SeriesDialog.enviaPedido(SeriesDialog.PEDIDO_ANULA, dadosAcesso, anulaSeries);
                        } catch (ParserConfigurationException ex) {
                            Logger.getLogger(PedidoAT.class.getName()).log(Level.SEVERE, null, ex);
                            System.exit(0);
                        }
                        break;
                    }
                    case "-ajuda":
                        System.out.println("---------------------------------------Utilização-------------------------------------------------\n"
                                + "Tipos de comunicações de series:\n"
                                + "\n"
                                + "Registar Séries:\n"
                                + "\"java -jar PedidoAT.jar -series -regista [UTILIZADOR] [PASSWORD] [TESTE] [CAMINHO_CHAVE_PUBLICA_AT] [CAMINHO_CHAVE_PRIVADA] [PASSWORD_CHAVE_PRIVADA] "
                                + "[SERIE] [TIPO_SERIE] [TIPO_DOC] [NUM_INICIO_SEQ] [DATA_INICIO_PREV_UTILIZ] [NUM_CERT_SW_FATUR] [OUTPUT_XML]\"\n"
                                + "\n"
                                + "Consultar Séries:\n"
                                + "\"java -jar PedidoAT.jar -series -consulta [UTILIZADOR] [PASSWORD] [TESTE] [CAMINHO_CHAVE_PUBLICA_AT] [CAMINHO_CHAVE_PRIVADA] [PASSWORD_CHAVE_PRIVADA] "
                                + "[SERIE]? [TIPO_SERIE]? [CLASSE_DOC]? [TIPO_DOC]? [COD_VALIDACAO_SERIE]? [DATA_REGISTO_DE]? [DATA_REGISTO_ATE]? [ESTADO]? [MEIO_PROCESSAMENTO]? [OUTPUT_XML]\"\n"
                                + "\n"
                                + "Finalizar Séries:\n"
                                + "\"java -jar PedidoAT.jar -series -finaliza [UTILIZADOR] [PASSWORD] [TESTE] [CAMINHO_CHAVE_PUBLICA_AT] [CAMINHO_CHAVE_PRIVADA] [PASSWORD_CHAVE_PRIVADA] "
                                + "[SERIE] [TIPO_DOC] [COD_VALIDACAO_SERIE] [SEQ_ULTIMO_DOC_EMITIDO] [JUSTIFICACAO]? [OUTPUT_XML]\"\n"
                                + "\n"
                                + "Anula Séries:\n"
                                + "\"java -jar PedidoAT.jar -series -anula [SERIE] [TIPODOC] [COD_VALIDACAO_SERIE]"
                                + "\n\n"
                                + "[SERIE]                      --> String  - 35 MAX\n"
                                + "[TIPO _ SERIE]               --> String  - 1 MAX\n"
                                + "[TIPO_DOC]                   --> String  - 2 MAX\n"
                                + "[NUM_INICIO_SEQ]             --> Integer - 1 MIN / 25 MAX\n"
                                + "[DATA_INICIO_PREV_UTILIZ]    --> Data    - YYYY-MM-DD\n"
                                + "[NUM_CERT_SW_FATUR]          --> Integer - Nr Certificado de Software\n"
                                + "[CLASSE_DOC]                 --> String  - 2 MAX\n"
                                + "[COD_VALIDACAO_SERIE]        --> String  - 8 MIN\n"
                                + "[DATA_REGISTO_DE]            --> Data    - YYYY-MM-DD\n"
                                + "[DATA_REGISTO_ATE]           --> Data    - YYYY-MM-DD\n"
                                + "[ESTADO]                     --> String  - 1 MAX\n"
                                + "[MEIO_PROCESSAMENTO]         --> String  - 2 MAX\n"
                                + "[SEQ_ULTIMO_DOC_EMITIDO]     --> Integer - 1 MIN / 25 MAX\n"
                                + "[JUSTIFICACAO]               --> String  - 4000 MAX\n");
                        break;
                    default:
                        break;
                }
            } else if (args.length == 9){
                SoapDialog.setSoapMsg(args[0], args[1], (args[2].equals("1")), Integer.parseInt(args[3]), args[4], args[5], args[6], args[7], args[8], false, false, false);
            } else if (args.length == 12) {
                    SoapDialog.setSoapMsg(args[0], args[1], (args[2].equals("1")), Integer.parseInt(args[3]), args[4], args[5], args[6], args[7], args[8], args[9].equals("1"), args[10].equals("1"), args[11].equals("1"));
            } else {
                System.out.println("Erro ao criar pedido!\n"
                        + "Faltam parametros\n"
                        + "Verifique os parametros inseridos\n"
                        + "" + args.length);
            }
        }
    }

}
