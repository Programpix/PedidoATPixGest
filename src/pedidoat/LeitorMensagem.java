package pedidoat;

/**
 * Created by Win10 on 09/10/2017.
 */

public class LeitorMensagem {
    public static String atCod = "";

    public static String leMensagem(String xml) {
        String rtnMensagem = "";
        if (xml == null) {
            rtnMensagem = "Ocorreu um erro ao conectar ao servido da AT\n" +
                    "Verifique o Utilizador / Password / data e hora do sistema.";
        } else if (xml.contains("<ATDocCodeID>")) {
            atCod = xml.substring(xml.indexOf("<ATDocCodeID>") + 13, xml.indexOf("</ATDocCodeID>"));
            String doc = xml.substring(xml.indexOf("<DocumentNumber>") + 16, xml.indexOf("</DocumentNumber>"));
            rtnMensagem = "Nr Documento: " + doc + "\nCódigo AT: " + atCod;
        } else if (xml.contains("<faultcode>")) {
            String cod = xml.substring(xml.indexOf("<faultcode>") + 11, xml.indexOf("</faultcode>"));
            String mensagem = xml.substring(xml.indexOf("<faultstring>") + 13, xml.indexOf("</faultstring>"));
            rtnMensagem = "Código de erro: " + cod + "\nMensagem de Erro: " + mensagem;
        } else if (xml.contains("<ReturnCode>")) {
            String cod = xml.substring(xml.indexOf("<ReturnCode>") + 12, xml.indexOf("</ReturnCode>"));
            rtnMensagem = "Código de erro: " + cod + "\nMensagem de erro: " + getMensagemErro(cod);
        } else if (xml.contains("Ocorreu um erro ao Gerar XML")) {
            rtnMensagem = "Ocorreu um erro ao Gerar XML\nVerificar validade do certificado.";
        }
        return rtnMensagem;
    }

    private static String getMensagemErro(String cod) {
        switch (cod) {
            case "1":
                return "Utilizador não preenchido";
            case "2":
                return "Tamanho do utilizador incorreto";
            case "3":
                return "NIF inválido";
            case "4":
                return "Utilizador com formato inválido";
            case "5":
                return "Subutilizador com formato inválido";
            case "6":
                return "Senha não preenchida";
            case "7":
                return "Codificação Base64 inválida";
            case "8":
                return "Cifra da chave pública inválida";
            case "9":
                return "Formato do campo Created inválido";
            case "10":
                return "Validade da credencial expirada";
            case "11":
                return "Chave simétrica inválida";
            case "12":
                return "Chave simétrica repetida";
            case "13":
                return "Estrutura da senha inválida";
            case "16":
                return "Chave de sessão inválida. Não foi possível decifrar o campo Created";
            case "17":
                return "Chave de sessão inválida. Não foi possível decifrar o campo Password";
            case "19":
                return "Data de criação do pedido não preenchida";
            case "20":
                return "Chave do pedido não preenchida";
            case "33":
                return "Pedido SOAP inválido";
            case "50":
                return "Header inexistente ou vazio";
            case "51":
                return "O NIF não está preenchido no Header";
            case "52":
                return "Não foi possível verificar se o utilizador tem permissões para aceder a esta operação";
            case "99":
                return "Erro na validação da senha (Senha errada, acesso suspenso, etc.)";
            case "-1":
                return "Parâmetro de entrada inválido";
            case "-2":
                return "O número do Documento Global não corresponde a nenhum Documento de Transporte existente";
            case "-3":
                return "Já foi inserido um Documento de Transporte com o número fornecido";
            case "-4":
                return "Já foi anulado o Documento de Transporte com o número fornecido";
            case "-5":
                return "Estado de Documento de Transporte inválido";
            case "-6":
                return "A Data de início de transporte não pode ser anterior à data atual";
            case "-7":
                return "O NIF do Remetente não corresponde ao NIF do Header do pedido";
            case "-8":
                return "O Código AT está preenchido mas não existe Documento de Transporte";
            case "-9":
                return "O nº de Documento de Transporte é diferente do anteriormente fornecido";
            case "-10":
                return "O Remetente não tem atividade registada";
            case "-11":
                return "O NIF do Adquirente não corresponde ao anteriormente fornecido";
            case "-12":
                return "Não foi possível verificar se o Remetente tem atividade aberta";
            case "-13":
                return "Não pode ser alterado um Documento de Transporte quando a Data de Início já decorreu";
            case "-14":
                return "As referências de Documento Global para Documentos com tipo de emissão 4, têm que ser do tipo 3";
            case "-15":
                return "Não pode adicionar referências para outros documentos, uma vez que este documento já é referenciado por documentos parciais";
            case "-16":
                return "Não pode alterar a data de emissão do documento";
            case "-17":
                return "A comunicação de documentos só é permitida até 3 meses após o início do transporte";
            case "-18":
                return "O tipo de documento não pode ser alterado";
            case "-19":
                return "O NIF do Remetente não corresponde ao anteriormente fornecido";
            case "-21":
                return "O documento deve ser comunicado com um máximo de 3 meses de antecedência";
            case "-99":
                return "Erro Interno";
            case "-100":
                return " A data início de transporte é inferior à data atual, pelo que esta informação será considerada uma mera comunicação de dados à AT";
            default:
                break;
        }
        return "";
    }
    
}
