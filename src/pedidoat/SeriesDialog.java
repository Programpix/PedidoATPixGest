/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package pedidoat;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.spec.InvalidKeySpecException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.TimeZone;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import pt.programpix.pos.Utilitarios.Base64;

/**
 *
 * @author rodrigogomes
 */
public class SeriesDialog extends javax.swing.JFrame {

    private static final String URL_AT_SERIES_TESTE = "https://servicos.portaldasfinancas.gov.pt:722/SeriesWSService";
    private static final String URL_AT_SERIES = "https://servicos.portaldasfinancas.gov.pt:422/SeriesWSService";

    private static final String SOAP_ACTION_SERIES_REGISTA = "http://at.gov.pt/SeriesWS/registarSerieRequest";
    private static final String SOAP_ACTION_SERIES_CONSULTA = "http://at.gov.pt/SeriesWS/consultarSeriesRequest";
    private static final String SOAP_ACTION_SERIES_FINALIZA = "http://at.gov.pt/SeriesWS/finalizarSerieRequest";
    private static final String SOAP_ACTION_SERIES_ANULA = "http://at.gov.pt/SeriesWS/anularSerieRequest";

    public static final int PEDIDO_REGISTA = 1,
            PEDIDO_CONSULTA = 2,
            PEDIDO_FINALIZA = 3,
            PEDIDO_ANULA = 4;

    public static final SimpleDateFormat FORMATO_DATA_AT = new SimpleDateFormat("yyyy-MM-dd");

    static void enviaPedido(int pedido, DadosAcesso dadosAcesso, Object objecto) throws ParserConfigurationException {
        switch (pedido) {
            case PEDIDO_REGISTA:
                RegistaSeries registaSeries = (RegistaSeries) objecto;
                dadosAcesso.setPath_output(dadosAcesso.getPath_output() + "/regista_" + registaSeries.getSerie() + "_" + registaSeries.getTipoDoc() + ".xml");
                if (registaSeries.getTipoDoc().equals("TODOS")) {
                    List<XMLClasse> xmlClasseList = new ArrayList<>();
                    List<String> listDoc = new ArrayList<>();
                    listDoc.add("FT");
                    listDoc.add("FS");
                    listDoc.add("FR");
                    listDoc.add("ND");
                    listDoc.add("NC");
                    listDoc.add("GR");
                    listDoc.add("GT");
                    listDoc.add("GA");
                    listDoc.add("GC");
                    listDoc.add("GD");
                    listDoc.add("CM");
                    //listDoc.add("CC");
                    //listDoc.add("FC");
                    listDoc.add("FO");
                    listDoc.add("NE");
                    listDoc.add("OU");
                    listDoc.add("OR");
                    listDoc.add("PF");
                    //listDoc.add("RP");
                    //listDoc.add("RE");
                    //listDoc.add("CS");
                    //listDoc.add("LD");
                    //listDoc.add("RA");
                    listDoc.add("RC");
                    listDoc.add("RG");
                    for (String doc : listDoc) {
                        registaSeries.setTipoDoc(doc);
                        registaSeries.setClasseDoc(retornaClasseDoc(doc));
                        String resposta = new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                                dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), registaSeries);
                        MensagemClasse mensagemClasse = leXMLResposta(PEDIDO_REGISTA, resposta);
                        xmlClasseList.add(new XMLClasse(mensagemClasse.getSerie(), mensagemClasse.getTipoDoc(), mensagemClasse.getCodValidacaoSerie(), mensagemClasse.getDataInicioPrevUtiliz(), mensagemClasse.getEstado(), mensagemClasse.getDataEstado(), mensagemClasse.getMsgResultOper()));
                    }

                    DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                    DocumentBuilder db = dbf.newDocumentBuilder();
                    Document doc = db.newDocument();

                    Element lista_series = doc.createElement("lista_series");
                    doc.appendChild(lista_series);

                    for (XMLClasse xml : xmlClasseList) {
                        Element serie = doc.createElement("serie");
                        lista_series.appendChild(serie);

                        Element nr_serie = doc.createElement("nr_serie");
                        nr_serie.appendChild(doc.createTextNode((xml.getNr_serie() != null && !xml.getNr_serie().isEmpty()) ? xml.getNr_serie() : ""));
                        serie.appendChild(nr_serie);

                        Element tipo_doc = doc.createElement("tipo_doc");
                        tipo_doc.appendChild(doc.createTextNode((xml.getTipo_doc() != null && !xml.getTipo_doc().isEmpty()) ? xml.getTipo_doc() : ""));
                        serie.appendChild(tipo_doc);

                        Element cod_validacao = doc.createElement("cod_validacao");
                        cod_validacao.appendChild(doc.createTextNode((xml.getCod_validacao() != null && !xml.getCod_validacao().isEmpty()) ? xml.getCod_validacao() : ""));
                        serie.appendChild(cod_validacao);

                        Element data_inicio = doc.createElement("data_inicio");
                        data_inicio.appendChild(doc.createTextNode((xml.getData_inicio() != null && !xml.getData_inicio().isEmpty()) ? xml.getData_inicio() : ""));
                        serie.appendChild(data_inicio);

                        Element estado = doc.createElement("estado");
                        estado.appendChild(doc.createTextNode((xml.getEstado() != null && !xml.getEstado().isEmpty()) ? xml.getEstado() : ""));
                        serie.appendChild(estado);

                        Element data_estado = doc.createElement("data_estado");
                        data_estado.appendChild(doc.createTextNode((xml.getData_estado() != null && !xml.getData_estado().isEmpty()) ? xml.getData_estado() : ""));
                        serie.appendChild(data_estado);

                        Element msg_resposta = doc.createElement("msg_resposta");
                        msg_resposta.appendChild(doc.createTextNode((xml.getMsg_resposta() != null && !xml.getMsg_resposta().isEmpty()) ? xml.getMsg_resposta() : ""));
                        serie.appendChild(msg_resposta);
                    }

                    try ( FileOutputStream output = new FileOutputStream(dadosAcesso.getPath_output())) {
                        TransformerFactory transformerFactory = TransformerFactory.newInstance();
                        Transformer transformer = transformerFactory.newTransformer();
                        DOMSource source = new DOMSource(doc);
                        StreamResult result = new StreamResult(output);
                        transformer.transform(source, result);
                    } catch (Exception ex) {
                        Logger.getLogger(SeriesDialog.class.getName()).log(Level.SEVERE, null, ex);
                        int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
                        System.exit(0);
                    } finally {
                        int res = JOptionPane.showOptionDialog(null,
                        "Mensagem:\n "+(xmlClasseList.get(0).getMsg_resposta()),
                        "Resposta do pedido",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE, null, null, null);
                        System.exit(0);
                    }
                } else {
                    registaSeries.setClasseDoc(retornaClasseDoc(registaSeries.getTipoDoc()));
                    String resposta = new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), registaSeries);
                    MensagemClasse mensagemClasse = leXMLResposta(PEDIDO_REGISTA, resposta);
                    XMLClasse xml = new XMLClasse(mensagemClasse.getSerie(), mensagemClasse.getTipoDoc(), mensagemClasse.getCodValidacaoSerie(), mensagemClasse.getDataInicioPrevUtiliz(), mensagemClasse.getEstado(), mensagemClasse.getDataEstado(), mensagemClasse.getMsgResultOper());

                    DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                    DocumentBuilder db = dbf.newDocumentBuilder();
                    Document doc = db.newDocument();

                    Element lista_series = doc.createElement("lista_series");
                    doc.appendChild(lista_series);

                    Element serie = doc.createElement("serie");
                    lista_series.appendChild(serie);

                    Element nr_serie = doc.createElement("nr_serie");
                    nr_serie.appendChild(doc.createTextNode((xml.getNr_serie() != null && !xml.getNr_serie().isEmpty()) ? xml.getNr_serie() : ""));
                    serie.appendChild(nr_serie);

                    Element tipo_doc = doc.createElement("tipo_doc");
                    tipo_doc.appendChild(doc.createTextNode((xml.getTipo_doc() != null && !xml.getTipo_doc().isEmpty()) ? xml.getTipo_doc() : ""));
                    serie.appendChild(tipo_doc);

                    Element cod_validacao = doc.createElement("cod_validacao");
                    cod_validacao.appendChild(doc.createTextNode((xml.getCod_validacao() != null && !xml.getCod_validacao().isEmpty()) ? xml.getCod_validacao() : ""));
                    serie.appendChild(cod_validacao);

                    Element data_inicio = doc.createElement("data_inicio");
                    data_inicio.appendChild(doc.createTextNode((xml.getData_inicio() != null && !xml.getData_inicio().isEmpty()) ? xml.getData_inicio() : ""));
                    serie.appendChild(data_inicio);

                    Element estado = doc.createElement("estado");
                    estado.appendChild(doc.createTextNode((xml.getEstado() != null && !xml.getEstado().isEmpty()) ? xml.getEstado() : ""));
                    serie.appendChild(estado);

                    Element data_estado = doc.createElement("data_estado");
                    data_estado.appendChild(doc.createTextNode((xml.getData_estado() != null && !xml.getData_estado().isEmpty()) ? xml.getData_estado() : ""));
                    serie.appendChild(data_estado);

                    Element msg_resposta = doc.createElement("msg_resposta");
                    msg_resposta.appendChild(doc.createTextNode((xml.getMsg_resposta() != null && !xml.getMsg_resposta().isEmpty()) ? xml.getMsg_resposta() : ""));
                    serie.appendChild(msg_resposta);

                    try ( FileOutputStream output = new FileOutputStream(dadosAcesso.getPath_output())) {
                        TransformerFactory transformerFactory = TransformerFactory.newInstance();
                        Transformer transformer = transformerFactory.newTransformer();
                        DOMSource source = new DOMSource(doc);
                        StreamResult result = new StreamResult(output);
                        transformer.transform(source, result);
                    } catch (Exception ex) {
                        Logger.getLogger(SeriesDialog.class.getName()).log(Level.SEVERE, null, ex);
                        int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
                        System.exit(0);
                    } finally {
                        System.exit(0);
                    }
                }
                break;

            case PEDIDO_CONSULTA:
                ConsultaSeries consultaSeries = (ConsultaSeries) objecto;
                dadosAcesso.setPath_output(dadosAcesso.getPath_output() + "/consulta.xml");
                new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 1,
                        dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), consultaSeries);
                break;

            case PEDIDO_FINALIZA:
                FinalizaSerie finalizaSerie = (FinalizaSerie) objecto;
                dadosAcesso.setPath_output(dadosAcesso.getPath_output() + "/finaliza_" + finalizaSerie.getSerie() + "_" + finalizaSerie.getTipoDoc() + ".xml");
                if (finalizaSerie.getTipoDoc().equals("TODOS")) {
                    finalizaSerie.setTipoDoc("FT");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("FT"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 2,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("FS");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("FS"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 2,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("FR");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("FR"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("ND");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("ND"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("NC");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("NC"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("GR");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("GR"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("GT");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("GT"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("GA");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("GA"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("GC");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("GC"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("GD");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("GD"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("CM");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("CM"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("CC");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("CC"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("FC");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("FC"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("FO");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("FO"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("NE");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("NE"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("OU");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("OU"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("OR");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("OR"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("PF");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("PF"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("RP");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("RP"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("RE");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("RE"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("CS");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("CS"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("LD");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("LD"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("RA");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("RA"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("RC");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("RC"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);

                    finalizaSerie.setTipoDoc("RG");
                    finalizaSerie.setClasseDoc(retornaClasseDoc("RG"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);
                } else {
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 2,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), finalizaSerie);
                }
                break;

            case PEDIDO_ANULA:
                AnulaSeries anulaSeries = (AnulaSeries) objecto;
                dadosAcesso.setPath_output(dadosAcesso.getPath_output() + "/anula_" + anulaSeries.getSerie() + "_" + anulaSeries.getTipoDoc() + ".xml");
                if (anulaSeries.getTipoDoc().equals("TODOS")) {
                    anulaSeries.setTipoDoc("FT");
                    anulaSeries.setClasseDoc(retornaClasseDoc("FT"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 2,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("FS");
                    anulaSeries.setClasseDoc(retornaClasseDoc("FS"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 2,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("FR");
                    anulaSeries.setClasseDoc(retornaClasseDoc("FR"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("ND");
                    anulaSeries.setClasseDoc(retornaClasseDoc("ND"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("NC");
                    anulaSeries.setClasseDoc(retornaClasseDoc("NC"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("GR");
                    anulaSeries.setClasseDoc(retornaClasseDoc("GR"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("GT");
                    anulaSeries.setClasseDoc(retornaClasseDoc("GT"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("GA");
                    anulaSeries.setClasseDoc(retornaClasseDoc("GA"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("GC");
                    anulaSeries.setClasseDoc(retornaClasseDoc("GC"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("GD");
                    anulaSeries.setClasseDoc(retornaClasseDoc("GD"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("CM");
                    anulaSeries.setClasseDoc(retornaClasseDoc("CM"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("CC");
                    anulaSeries.setClasseDoc(retornaClasseDoc("CC"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("FC");
                    anulaSeries.setClasseDoc(retornaClasseDoc("FC"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("FO");
                    anulaSeries.setClasseDoc(retornaClasseDoc("FO"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("NE");
                    anulaSeries.setClasseDoc(retornaClasseDoc("NE"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("OU");
                    anulaSeries.setClasseDoc(retornaClasseDoc("OU"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("OR");
                    anulaSeries.setClasseDoc(retornaClasseDoc("OR"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("PF");
                    anulaSeries.setClasseDoc(retornaClasseDoc("PF"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("RP");
                    anulaSeries.setClasseDoc(retornaClasseDoc("RP"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("RE");
                    anulaSeries.setClasseDoc(retornaClasseDoc("RE"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("CS");
                    anulaSeries.setClasseDoc(retornaClasseDoc("CS"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("LD");
                    anulaSeries.setClasseDoc(retornaClasseDoc("LD"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("RA");
                    anulaSeries.setClasseDoc(retornaClasseDoc("RA"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("RC");
                    anulaSeries.setClasseDoc(retornaClasseDoc("RC"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);

                    anulaSeries.setTipoDoc("RG");
                    anulaSeries.setClasseDoc(retornaClasseDoc("RG"));
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 0,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);
                } else {
                    new SeriesDialog().setSoapMsg(dadosAcesso.getUtilizador(), dadosAcesso.getPassword(), dadosAcesso.getTeste().equals("1"), 3,
                            dadosAcesso.getPath_chave_publica(), dadosAcesso.getPath_chave_privada(), dadosAcesso.getPassword_chave_privada(), false, dadosAcesso.getPath_output(), anulaSeries);
                }
                break;
            default:
                throw new AssertionError();
        }
    }

    private XMLClasse retornaXMLClasse(MensagemClasse msgClasse) {
        return new XMLClasse(msgClasse.getSerie(), msgClasse.getTipoDoc(), msgClasse.getCodValidacaoSerie(), msgClasse.getDataInicioPrevUtiliz(), msgClasse.getEstado(), msgClasse.getDataEstado(), msgClasse.getMsgResultOper());
    }

    /**
     * Creates new form SeriesDialog
     */
    public SeriesDialog() {
        initComponents();

        if (cb_xml_registo.isSelected()) {
            txt_body_registo.setEnabled(true);
            btn_xml_registo.setEnabled(true);

            txt_nr_serie_registo.setEnabled(false);
            cb_tipo_serie_registo.setEnabled(false);
            cb_doc_registo.setEnabled(false);
            txt_inicio_serie_registo.setEnabled(false);
            txt_data_inicio_registo.setEnabled(false);
            txt_nr_cert_registo.setEnabled(false);
        } else {
            txt_body_registo.setEnabled(false);
            btn_xml_registo.setEnabled(false);

            txt_nr_serie_registo.setEnabled(true);
            cb_tipo_serie_registo.setEnabled(true);
            cb_doc_registo.setEnabled(true);
            txt_inicio_serie_registo.setEnabled(true);
            txt_data_inicio_registo.setEnabled(true);
            txt_nr_cert_registo.setEnabled(true);
        }

        if (cb_xml_consulta.isSelected()) {
            txt_body_consulta.setEnabled(true);
            btn_xml_consulta.setEnabled(true);

            txt_serie_consulta.setEnabled(false);
            cb_tipo_serie_consulta.setEnabled(false);
            cb_doc_consulta.setEnabled(false);
            txt_atcud_consulta.setEnabled(false);
            txt_registo_de_consulta.setEnabled(false);
            txt_registo_ate_consulta.setEnabled(false);
            cb_estado_consulta.setEnabled(false);
            cb_meio_processamento_consulta.setEnabled(false);
            txt_output_consulta.setEnabled(false);
        } else {
            txt_body_consulta.setEnabled(false);
            btn_xml_consulta.setEnabled(false);

            txt_serie_consulta.setEnabled(true);
            cb_tipo_serie_consulta.setEnabled(true);
            cb_doc_consulta.setEnabled(true);
            txt_atcud_consulta.setEnabled(true);
            txt_registo_de_consulta.setEnabled(true);
            txt_registo_ate_consulta.setEnabled(true);
            cb_estado_consulta.setEnabled(true);
            cb_meio_processamento_consulta.setEnabled(true);
            txt_output_consulta.setEnabled(true);
        }

        if (cb_xml_finaliza.isSelected()) {
            txt_body_finaliza.setEnabled(true);
            btn_xml_finaliza.setEnabled(true);

            txt_serie_finaliza.setEnabled(false);
            cb_doc_finaliza.setEnabled(false);
            txt_atcud_finaliza.setEnabled(false);
            txt_ultimo_nr_finaliza.setEnabled(false);
            txt_justificacao_finaliza.setEnabled(false);
        } else {
            txt_body_finaliza.setEnabled(false);
            btn_xml_finaliza.setEnabled(false);

            txt_serie_finaliza.setEnabled(true);
            cb_doc_finaliza.setEnabled(true);
            txt_atcud_finaliza.setEnabled(true);
            txt_ultimo_nr_finaliza.setEnabled(true);
            txt_justificacao_finaliza.setEnabled(true);
        }

        if (cb_xml_anula.isSelected()) {
            txt_body_anula.setEnabled(true);
            btn_xml_anula.setEnabled(true);

            txt_serie_anula.setEnabled(false);
            cb_doc_anula.setEnabled(false);
            txt_atcud_anula.setEnabled(false);
            //txt_motivo_anula.setEnabled(false);
            cb_declaracao_anula.setEnabled(false);
        } else {
            txt_body_anula.setEnabled(false);
            btn_xml_anula.setEnabled(false);

            txt_serie_anula.setEnabled(true);
            cb_doc_anula.setEnabled(true);
            txt_atcud_anula.setEnabled(true);
            //txt_motivo_anula.setEnabled(true);
            cb_declaracao_anula.setEnabled(true);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        txt_utilizador = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        btn_enviar = new javax.swing.JButton();
        btn_sair = new javax.swing.JButton();
        cb_ambiente = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txt_chave_privada = new javax.swing.JTextField();
        txt_chave_publica = new javax.swing.JTextField();
        btn_chave_at = new javax.swing.JButton();
        btn_chave_privada = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txt_password_cert = new javax.swing.JPasswordField();
        txt_password = new javax.swing.JPasswordField();
        cb_oal = new javax.swing.JCheckBox();
        painel_operacao = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        cb_xml_registo = new javax.swing.JCheckBox();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        txt_body_registo = new javax.swing.JTextField();
        txt_nr_serie_registo = new javax.swing.JTextField();
        cb_tipo_serie_registo = new javax.swing.JComboBox<>();
        cb_doc_registo = new javax.swing.JComboBox<>();
        txt_inicio_serie_registo = new javax.swing.JTextField();
        txt_nr_cert_registo = new javax.swing.JTextField();
        txt_output_registo = new javax.swing.JTextField();
        btn_xml_registo = new javax.swing.JButton();
        btn_output_registo = new javax.swing.JButton();
        txt_data_inicio_registo = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        txt_serie_consulta = new javax.swing.JTextField();
        cb_xml_consulta = new javax.swing.JCheckBox();
        jLabel24 = new javax.swing.JLabel();
        txt_body_consulta = new javax.swing.JTextField();
        cb_tipo_serie_consulta = new javax.swing.JComboBox<>();
        cb_doc_consulta = new javax.swing.JComboBox<>();
        txt_atcud_consulta = new javax.swing.JTextField();
        cb_estado_consulta = new javax.swing.JComboBox<>();
        cb_meio_processamento_consulta = new javax.swing.JComboBox<>();
        btn_xml_consulta = new javax.swing.JButton();
        jLabel25 = new javax.swing.JLabel();
        txt_output_consulta = new javax.swing.JTextField();
        btn_output_consulta = new javax.swing.JButton();
        txt_registo_de_consulta = new javax.swing.JTextField();
        txt_registo_ate_consulta = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        txt_body_finaliza = new javax.swing.JTextField();
        txt_serie_finaliza = new javax.swing.JTextField();
        cb_doc_finaliza = new javax.swing.JComboBox<>();
        txt_atcud_finaliza = new javax.swing.JTextField();
        txt_ultimo_nr_finaliza = new javax.swing.JTextField();
        txt_justificacao_finaliza = new javax.swing.JTextField();
        txt_output_finaliza = new javax.swing.JTextField();
        cb_xml_finaliza = new javax.swing.JCheckBox();
        btn_xml_finaliza = new javax.swing.JButton();
        btn_output_finaliza = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        txt_body_anula = new javax.swing.JTextField();
        txt_serie_anula = new javax.swing.JTextField();
        cb_doc_anula = new javax.swing.JComboBox<>();
        txt_atcud_anula = new javax.swing.JTextField();
        txt_output_anula = new javax.swing.JTextField();
        cb_xml_anula = new javax.swing.JCheckBox();
        btn_xml_anula = new javax.swing.JButton();
        btn_output_anula = new javax.swing.JButton();
        cb_declaracao_anula = new javax.swing.JCheckBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel1.setText("Utilizador AT");

        txt_utilizador.setToolTipText("");

        jLabel2.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel2.setText("Password AT");

        btn_enviar.setText("Enviar");
        btn_enviar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_enviarActionPerformed(evt);
            }
        });

        btn_sair.setText("Sair");
        btn_sair.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_sairActionPerformed(evt);
            }
        });

        cb_ambiente.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ambiente de Testes", "Ambiente de Produção" }));
        cb_ambiente.setSelectedIndex(1);

        jLabel7.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel7.setText("Tipo de Ambiente");

        jLabel9.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel9.setText("Chave Publica AT");

        btn_chave_at.setText("Selecionar");
        btn_chave_at.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_chave_atActionPerformed(evt);
            }
        });

        btn_chave_privada.setText("Selecionar");
        btn_chave_privada.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_chave_privadaActionPerformed(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel10.setText("Chave Privada");

        jLabel11.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel11.setText("Password da Chave Privada");

        cb_oal.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        cb_oal.setText("Utilizar timestamp do Observatório Astronómico de Lisboa");
        cb_oal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_oalActionPerformed(evt);
            }
        });

        painel_operacao.setTabLayoutPolicy(javax.swing.JTabbedPane.SCROLL_TAB_LAYOUT);
        painel_operacao.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N

        jLabel16.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel16.setText("Ficheiro XML");

        jLabel17.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel17.setText("Nº de Serie");

        jLabel18.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel18.setText("Tipo de Serie");

        jLabel19.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel19.setText("Tipo Doc");

        jLabel20.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel20.setText("Nº de Inicio de Seq");

        cb_xml_registo.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        cb_xml_registo.setText("Carregar Body XML");
        cb_xml_registo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_xml_registoActionPerformed(evt);
            }
        });

        jLabel21.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel21.setText("Data de Inicio");

        jLabel22.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel22.setText("Nº Certificado");

        jLabel23.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel23.setText("Caminho de Output");

        cb_tipo_serie_registo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "N - Normal", "F - Formação", "R - Recuperação" }));

        cb_doc_registo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "FT - Fatura", "FS - Fatura Simplificada", "FR - Fatura-recibo", "ND - Nota de débito", "NC - Nota de crédito", "GR - Guia de remessa", "GT - Guia de transporte", "GA - Guia de movimentação de ativos fixos próprios", "GC - Guia de consignação", "GD - Guia ou nota de devolução", "CM - Consulta de mesa", "CC - Crédito de consignação", "FC - Fatura de consignação", "FO - Folha de obra", "NE - Nota de encomenda", "OU - Outros", "OR - Orçamentos", "PF - Pró-forma", "RP - Prémio ou recibo de prémio", "RE - Estorno ou recibo de estorno", "CS - Imputação a cosseguradoras", "LD - Imputação a cosseguradora líder", "RA - Resseguro aceite", "RC - Recibo emitido no âmbito do regime de IVA de Caixa", "RG - Outros recibos emitidos" }));

        btn_xml_registo.setText("Selecionar");

        btn_output_registo.setText("Selecionar");
        btn_output_registo.setSize(new java.awt.Dimension(78, 23));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(9, 9, 9)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel17)
                            .addComponent(jLabel16)
                            .addComponent(jLabel18)
                            .addComponent(jLabel19)
                            .addComponent(jLabel20))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txt_body_registo)
                                    .addComponent(cb_xml_registo))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btn_xml_registo, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txt_nr_serie_registo)
                            .addComponent(cb_tipo_serie_registo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cb_doc_registo, 0, 677, Short.MAX_VALUE)
                            .addComponent(txt_inicio_serie_registo)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel21)
                            .addComponent(jLabel22)
                            .addComponent(jLabel23))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txt_output_registo, javax.swing.GroupLayout.DEFAULT_SIZE, 554, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btn_output_registo, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txt_nr_cert_registo)
                            .addComponent(txt_data_inicio_registo))))
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cb_xml_registo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel16)
                    .addComponent(txt_body_registo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_xml_registo))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(txt_nr_serie_registo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(cb_tipo_serie_registo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(cb_doc_registo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(txt_inicio_serie_registo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txt_data_inicio_registo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel22)
                    .addComponent(txt_nr_cert_registo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel23)
                    .addComponent(txt_output_registo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_output_registo))
                .addGap(65, 65, 65))
        );

        painel_operacao.addTab("Registo de Série", jPanel1);

        jLabel3.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel3.setText("Serie");

        jLabel4.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel4.setText("Tipo Serie");

        jLabel5.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel5.setText("Tipo Doc");

        jLabel6.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel6.setText("ATCud");

        jLabel8.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel8.setText("Registo De");

        jLabel12.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel12.setText("Registo Ate");

        jLabel14.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel14.setText("Estado");

        jLabel15.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel15.setText("Meio de Processamento");

        cb_xml_consulta.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        cb_xml_consulta.setText("Carregar Body XML");
        cb_xml_consulta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_xml_consultaActionPerformed(evt);
            }
        });

        jLabel24.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel24.setText("Ficheiro XML");

        cb_tipo_serie_consulta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "N - Normal", "F - Formação", "R - Recuperação" }));

        cb_doc_consulta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "FT - Fatura", "FS - Fatura Simplificada", "FR - Fatura-recibo", "ND - Nota de débito", "NC - Nota de crédito", "GR - Guia de remessa", "GT - Guia de transporte", "GA - Guia de movimentação de ativos fixos próprios", "GC - Guia de consignação", "GD - Guia ou nota de devolução", "CM - Consulta de mesa", "CC - Crédito de consignação", "FC - Fatura de consignação", "FO - Folha de obra", "NE - Nota de encomenda", "OU - Outros", "OR - Orçamentos", "PF - Pró-forma", "RP - Prémio ou recibo de prémio", "RE - Estorno ou recibo de estorno", "CS - Imputação a cosseguradoras", "LD - Imputação a cosseguradora líder", "RA - Resseguro aceite", "RC - Recibo emitido no âmbito do regime de IVA de Caixa", "RG - Outros recibos emitidos" }));

        cb_estado_consulta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "A - Ativa", "N - Anulada", "F - Finalizada" }));

        cb_meio_processamento_consulta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "PI - Programa Informático de Faturação", "PF - Portal das Finanças", "OM - Outros meios eletrónicos" }));

        btn_xml_consulta.setText("Selecionar");

        jLabel25.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel25.setText("Caminho de Output");

        btn_output_consulta.setText("Selecionar");
        btn_output_consulta.setMaximumSize(new java.awt.Dimension(78, 23));
        btn_output_consulta.setMinimumSize(new java.awt.Dimension(78, 23));
        btn_output_consulta.setPreferredSize(new java.awt.Dimension(78, 23));
        btn_output_consulta.setSize(new java.awt.Dimension(78, 23));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel25)
                    .addComponent(jLabel24)
                    .addComponent(jLabel15)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6)
                    .addComponent(jLabel8)
                    .addComponent(jLabel12)
                    .addComponent(jLabel14))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txt_body_consulta, javax.swing.GroupLayout.DEFAULT_SIZE, 520, Short.MAX_VALUE)
                            .addComponent(txt_output_consulta))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btn_xml_consulta, javax.swing.GroupLayout.DEFAULT_SIZE, 117, Short.MAX_VALUE)
                            .addComponent(btn_output_consulta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addComponent(cb_meio_processamento_consulta, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cb_estado_consulta, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txt_atcud_consulta)
                    .addComponent(cb_doc_consulta, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cb_tipo_serie_consulta, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txt_serie_consulta)
                    .addComponent(cb_xml_consulta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txt_registo_de_consulta)
                    .addComponent(txt_registo_ate_consulta))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(7, 7, 7)
                .addComponent(cb_xml_consulta)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(txt_body_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_xml_consulta))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txt_serie_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cb_tipo_serie_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cb_doc_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txt_atcud_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txt_registo_de_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txt_registo_ate_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(cb_estado_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(cb_meio_processamento_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(txt_output_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_output_consulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        painel_operacao.addTab("Consultar Série", jPanel2);

        jLabel26.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel26.setText("Ficheiro XML");

        jLabel27.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel27.setText("Serie");

        jLabel29.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel29.setText("Tipo Doc");

        jLabel30.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel30.setText("ATCud");

        jLabel31.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel31.setText("Nº Ultimo Doc Emitido");

        jLabel32.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel32.setText("Justificação");

        jLabel33.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel33.setText("Caminho de Output");

        cb_doc_finaliza.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "FT - Fatura", "FS - Fatura Simplificada", "FR - Fatura-recibo", "ND - Nota de débito", "NC - Nota de crédito", "GR - Guia de remessa", "GT - Guia de transporte", "GA - Guia de movimentação de ativos fixos próprios", "GC - Guia de consignação", "GD - Guia ou nota de devolução", "CM - Consulta de mesa", "CC - Crédito de consignação", "FC - Fatura de consignação", "FO - Folha de obra", "NE - Nota de encomenda", "OU - Outros", "OR - Orçamentos", "PF - Pró-forma", "RP - Prémio ou recibo de prémio", "RE - Estorno ou recibo de estorno", "CS - Imputação a cosseguradoras", "LD - Imputação a cosseguradora líder", "RA - Resseguro aceite", "RC - Recibo emitido no âmbito do regime de IVA de Caixa", "RG - Outros recibos emitidos" }));

        cb_xml_finaliza.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        cb_xml_finaliza.setText("Carregar Body XML");
        cb_xml_finaliza.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_xml_finalizaActionPerformed(evt);
            }
        });

        btn_xml_finaliza.setText("Selecionar");

        btn_output_finaliza.setText("Selecionar");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel31, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel32, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel33, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel26, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel27, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel29, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel30, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(txt_body_finaliza)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_xml_finaliza, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(txt_serie_finaliza)
                    .addComponent(cb_xml_finaliza, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(txt_output_finaliza)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_output_finaliza, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(cb_doc_finaliza, 0, 656, Short.MAX_VALUE)
                    .addComponent(txt_atcud_finaliza)
                    .addComponent(txt_ultimo_nr_finaliza)
                    .addComponent(txt_justificacao_finaliza))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cb_xml_finaliza)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(txt_body_finaliza, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_xml_finaliza))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel27)
                    .addComponent(txt_serie_finaliza, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel29)
                    .addComponent(cb_doc_finaliza, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel30)
                    .addComponent(txt_atcud_finaliza, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel31)
                    .addComponent(txt_ultimo_nr_finaliza, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel32)
                    .addComponent(txt_justificacao_finaliza, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel33)
                    .addComponent(txt_output_finaliza, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_output_finaliza))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        painel_operacao.addTab("Finalizar Série", jPanel3);

        jLabel28.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel28.setText("Ficheiro XML");

        jLabel34.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel34.setText("Serie");

        jLabel35.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel35.setText("Tipo Doc");

        jLabel36.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel36.setText("ATCud");

        jLabel39.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel39.setText("Caminho de Output");

        cb_doc_anula.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "FT - Fatura", "FS - Fatura Simplificada", "FR - Fatura-recibo", "ND - Nota de débito", "NC - Nota de crédito", "GR - Guia de remessa", "GT - Guia de transporte", "GA - Guia de movimentação de ativos fixos próprios", "GC - Guia de consignação", "GD - Guia ou nota de devolução", "CM - Consulta de mesa", "CC - Crédito de consignação", "FC - Fatura de consignação", "FO - Folha de obra", "NE - Nota de encomenda", "OU - Outros", "OR - Orçamentos", "PF - Pró-forma", "RP - Prémio ou recibo de prémio", "RE - Estorno ou recibo de estorno", "CS - Imputação a cosseguradoras", "LD - Imputação a cosseguradora líder", "RA - Resseguro aceite", "RC - Recibo emitido no âmbito do regime de IVA de Caixa", "RG - Outros recibos emitidos" }));

        cb_xml_anula.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        cb_xml_anula.setText("Carregar Body XML");
        cb_xml_anula.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_xml_anulaActionPerformed(evt);
            }
        });

        btn_xml_anula.setText("Selecionar");

        btn_output_anula.setText("Selecionar");

        cb_declaracao_anula.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        cb_declaracao_anula.setText("Declaração não emissão");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel39, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel36, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel35, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel34, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel28, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(txt_body_anula)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_xml_anula, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(txt_serie_anula)
                    .addComponent(cb_xml_anula, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(txt_output_anula)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_output_anula, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(cb_doc_anula, 0, 677, Short.MAX_VALUE)
                    .addComponent(txt_atcud_anula)
                    .addComponent(cb_declaracao_anula, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cb_xml_anula)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel28)
                    .addComponent(txt_body_anula, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_xml_anula))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel34)
                    .addComponent(txt_serie_anula, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel35)
                    .addComponent(cb_doc_anula, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel36)
                    .addComponent(txt_atcud_anula, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cb_declaracao_anula)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel39)
                    .addComponent(txt_output_anula, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_output_anula))
                .addContainerGap(124, Short.MAX_VALUE))
        );

        painel_operacao.addTab("Anular Série", jPanel4);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(75, 75, 75)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel10)
                                    .addComponent(jLabel9)
                                    .addComponent(jLabel7)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel1)))
                            .addGroup(layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel11)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cb_ambiente, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txt_utilizador)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(txt_chave_privada, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btn_chave_privada, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(txt_chave_publica)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btn_chave_at, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txt_password, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txt_password_cert, javax.swing.GroupLayout.Alignment.TRAILING)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(cb_oal))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(btn_sair)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btn_enviar))
                            .addComponent(painel_operacao))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txt_utilizador, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txt_password, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cb_ambiente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txt_chave_publica, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_chave_at))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txt_chave_privada, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_chave_privada))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txt_password_cert, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(painel_operacao, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(cb_oal)
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_enviar)
                    .addComponent(btn_sair))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_chave_atActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_chave_atActionPerformed
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Certificado JKS", "jks");
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fc.setFileFilter(new FileNameExtensionFilter("Certificado p7b", "p7b"));
        fc.setFileFilter(filter);

        if (fc.showOpenDialog(SeriesDialog.this) == JFileChooser.APPROVE_OPTION) {
            txt_chave_publica.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }//GEN-LAST:event_btn_chave_atActionPerformed

    private void btn_chave_privadaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_chave_privadaActionPerformed
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Ficheiro PFX", "pfx");
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fc.setFileFilter(filter);

        if (fc.showOpenDialog(SeriesDialog.this) == JFileChooser.APPROVE_OPTION) {
            txt_chave_privada.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }//GEN-LAST:event_btn_chave_privadaActionPerformed

    private void btn_sairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_sairActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btn_sairActionPerformed

    private void btn_enviarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_enviarActionPerformed
        try {
            getHora();
        } catch (Exception ex) {
            Logger.getLogger(SoapDialog.class.getName()).log(Level.SEVERE, null, ex);
            int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
            System.exit(0);
        }
        if (txt_utilizador.getText().isEmpty() || txt_password.getText().isEmpty() || txt_chave_publica.getText().isEmpty() || txt_chave_privada.getText().isEmpty() || txt_password_cert.getText().isEmpty()) {
            JOptionPane.showMessageDialog(SeriesDialog.this, "Campos Obrigatórios\n"
                    + "-Preencher campo de utilizador\n"
                    + "-Preencher campo password\n"
                    + "-Escolher Chave Publica da AT\n"
                    + "-Escolher Chave Privada\n"
                    + "-Preencher campo password da chave privada"
                    + "-Escolher pasta de destino da resposta da AT.(Opcional)",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
        } else {
            char[] c = txt_password.getPassword();
            String password = "";
            for (int i = 0; i < c.length; i++) {
                password += c[i];
            }
            c = txt_password_cert.getPassword();
            String password_cert = "";
            for (int i = 0; i < c.length; i++) {
                password_cert += c[i];
            }
            System.out.println("A utilizar hora do " + (cb_oal.isSelected() ? "OAL" : "PC"));

            setSoapMsg(txt_utilizador.getText(), password, (cb_ambiente.getSelectedIndex() == 0), painel_operacao.getSelectedIndex(),
                    txt_chave_publica.getText(), txt_chave_privada.getText(), password_cert, cb_oal.isSelected(), "", null);

        }
    }//GEN-LAST:event_btn_enviarActionPerformed

    private void cb_oalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_oalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cb_oalActionPerformed

    private void cb_xml_consultaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_xml_consultaActionPerformed
        if (cb_xml_consulta.isSelected()) {
            txt_body_consulta.setEnabled(true);
            btn_xml_consulta.setEnabled(true);

            txt_serie_consulta.setEnabled(false);
            cb_tipo_serie_consulta.setEnabled(false);
            cb_doc_consulta.setEnabled(false);
            txt_atcud_consulta.setEnabled(false);
            txt_registo_de_consulta.setEnabled(false);
            txt_registo_ate_consulta.setEnabled(false);
            cb_estado_consulta.setEnabled(false);
            cb_meio_processamento_consulta.setEnabled(false);
            txt_output_consulta.setEnabled(false);
        } else {
            txt_body_consulta.setEnabled(false);
            btn_xml_consulta.setEnabled(false);

            txt_serie_consulta.setEnabled(true);
            cb_tipo_serie_consulta.setEnabled(true);
            cb_doc_consulta.setEnabled(true);
            txt_atcud_consulta.setEnabled(true);
            txt_registo_de_consulta.setEnabled(true);
            txt_registo_ate_consulta.setEnabled(true);
            cb_estado_consulta.setEnabled(true);
            cb_meio_processamento_consulta.setEnabled(true);
            txt_output_consulta.setEnabled(true);
        }
    }//GEN-LAST:event_cb_xml_consultaActionPerformed

    private void cb_xml_anulaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_xml_anulaActionPerformed
        if (cb_xml_anula.isSelected()) {
            txt_body_anula.setEnabled(true);
            btn_xml_anula.setEnabled(true);

            txt_serie_anula.setEnabled(false);
            cb_doc_anula.setEnabled(false);
            txt_atcud_anula.setEnabled(false);
            //txt_motivo_anula.setEnabled(false);
            cb_declaracao_anula.setEnabled(false);
        } else {
            txt_body_anula.setEnabled(false);
            btn_xml_anula.setEnabled(false);

            txt_serie_anula.setEnabled(true);
            cb_doc_anula.setEnabled(true);
            txt_atcud_anula.setEnabled(true);
            //txt_motivo_anula.setEnabled(true);
            cb_declaracao_anula.setEnabled(true);
        }
    }//GEN-LAST:event_cb_xml_anulaActionPerformed

    private void cb_xml_registoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_xml_registoActionPerformed
        if (cb_xml_registo.isSelected()) {
            txt_body_registo.setEnabled(true);
            btn_xml_registo.setEnabled(true);

            txt_nr_serie_registo.setEnabled(false);
            cb_tipo_serie_registo.setEnabled(false);
            cb_doc_registo.setEnabled(false);
            txt_inicio_serie_registo.setEnabled(false);
            txt_data_inicio_registo.setEnabled(false);
            txt_nr_cert_registo.setEnabled(false);
        } else {
            txt_body_registo.setEnabled(false);
            btn_xml_registo.setEnabled(false);

            txt_nr_serie_registo.setEnabled(true);
            cb_tipo_serie_registo.setEnabled(true);
            cb_doc_registo.setEnabled(true);
            txt_inicio_serie_registo.setEnabled(true);
            txt_data_inicio_registo.setEnabled(true);
            txt_nr_cert_registo.setEnabled(true);
        }
    }//GEN-LAST:event_cb_xml_registoActionPerformed

    private void cb_xml_finalizaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_xml_finalizaActionPerformed
        if (cb_xml_finaliza.isSelected()) {
            txt_body_finaliza.setEnabled(true);
            btn_xml_finaliza.setEnabled(true);

            txt_serie_finaliza.setEnabled(false);
            cb_doc_finaliza.setEnabled(false);
            txt_atcud_finaliza.setEnabled(false);
            txt_ultimo_nr_finaliza.setEnabled(false);
            txt_justificacao_finaliza.setEnabled(false);
        } else {
            txt_body_finaliza.setEnabled(false);
            btn_xml_finaliza.setEnabled(false);

            txt_serie_finaliza.setEnabled(true);
            cb_doc_finaliza.setEnabled(true);
            txt_atcud_finaliza.setEnabled(true);
            txt_ultimo_nr_finaliza.setEnabled(true);
            txt_justificacao_finaliza.setEnabled(true);
        }
    }//GEN-LAST:event_cb_xml_finalizaActionPerformed

    public String geraRequest(String user, String pathBody, boolean usa_xml, int operacao, Object objeto) {
        String oRequest = "";
        oRequest += "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n";
        oRequest += "<S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\">\n";
        oRequest += "<S:Header>\n";
        oRequest += "<wss:Security xmlns:wss=\"http://schemas.xmlsoap.org/ws/2002/12/secext\">\n";
        oRequest += "<wss:UsernameToken>\n";
        oRequest += "<wss:Username>" + user + "</wss:Username>\n";
        oRequest += "<wss:Password>" + b64EncryptedPassword + "</wss:Password>\n";
        oRequest += "<wss:Nonce>" + b64EncryptedSimetricKey + "</wss:Nonce>\n";
        try {
            oRequest += "<wss:Created>" + b64EncryptedTimestamp + "</wss:Created>\n";
        } catch (Exception ex) {
            Logger.getLogger(SeriesDialog.class.getName()).log(Level.SEVERE, null, ex);
            int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
            System.exit(0);
        }
        oRequest += "</wss:UsernameToken>\n";
        oRequest += "</wss:Security>\n";
        oRequest += "</S:Header>\n";
        if (usa_xml) {
            oRequest += "" + retornaBody(pathBody);
        } else {
            oRequest += "<S:Body>\n";
            switch (operacao) {
                case 0:
                    oRequest += geraBodyRegisto(objeto);
                    break;
                case 1:
                    oRequest += geraBodyConsulta(objeto);
                    break;
                case 2:
                    oRequest += geraBodyFinaliza(objeto);
                    break;
                case 3:
                    oRequest += geraBodyAnula(objeto);
                    break;
                default:
                    break;
            }
            oRequest += "</S:Body>\n";
        }
        oRequest += "</S:Envelope>";
        return oRequest;
    }

    String geraBodyRegisto(Object objeto) {
        RegistaSeries registaSeries = null;
        if (objeto == null) {
            String tipoSerie = "";
            String tipoDoc = retornaTipoDoc(cb_doc_registo.getSelectedIndex());
            String classeDoc = retornaClasseDoc(tipoDoc);
            switch (cb_tipo_serie_registo.getSelectedIndex()) {
                case 2:
                    tipoSerie = "R";
                    break;
                case 1:
                    tipoSerie = "F";
                    break;
                default:
                    tipoSerie = "N";
                    break;
            }

            registaSeries = new RegistaSeries(txt_nr_serie_registo.getText(), tipoSerie, classeDoc, tipoDoc, Integer.parseInt(txt_inicio_serie_registo.getText()),
                    FORMATO_DATA_AT.format(txt_data_inicio_registo.getText()), txt_nr_cert_registo.getText(), "PI");
        } else {
            registaSeries = (RegistaSeries) objeto;
        }

        String doc = "";
        doc += "<ns0:registarSerie xmlns:ns0=\"http://at.gov.pt/\">\n";
        doc += "<serie>" + registaSeries.getSerie() + "</serie>\n";
        doc += "<tipoSerie>" + registaSeries.getTipoSerie() + "</tipoSerie>\n";
        doc += "<classeDoc>" + registaSeries.getClasseDoc() + "</classeDoc>\n";
        doc += "<tipoDoc>" + registaSeries.getTipoDoc() + "</tipoDoc>\n";
        doc += "<numInicialSeq>" + registaSeries.getNumInicialSeq() + "</numInicialSeq>\n";
        doc += "<dataInicioPrevUtiliz>" + registaSeries.getDataInicioPrevUtiliz() + "</dataInicioPrevUtiliz>\n";
        doc += "<numCertSWFatur>" + registaSeries.getNumCertSWFatur() + "</numCertSWFatur>\n";
        doc += "<meioProcessamento>" + registaSeries.getMeioProcessamento() + "</meioProcessamento>\n";
        doc += "</ns0:registarSerie>\n";

        return doc;
    }

    String geraBodyConsulta(Object objeto) {
        ConsultaSeries consultaSeries = null;
        if (objeto == null) {

            String tipoSerie = "";
            String tipoDoc = "";
            if (cb_doc_consulta.getSelectedIndex() > 0) {
                int tipo = cb_doc_consulta.getSelectedIndex() - 1;
                tipoDoc = retornaTipoDoc(tipo);
            }
            String classeDoc = retornaClasseDoc(tipoDoc);

            switch (cb_tipo_serie_consulta.getSelectedIndex()) {
                case 1:
                    tipoSerie = "N";
                    break;

                case 2:
                    tipoSerie = "F";
                    break;

                case 3:
                    tipoSerie = "R";
                    break;
                default:
                    tipoSerie = "";
            }

            consultaSeries = new ConsultaSeries(txt_serie_consulta.getText(), tipoSerie, classeDoc, tipoDoc, txt_atcud_consulta.getText(),
                    (!txt_registo_de_consulta.getText().isEmpty() ? FORMATO_DATA_AT.format(txt_registo_de_consulta.getText()) : ""),
                    (!txt_registo_ate_consulta.getText().isEmpty() ? FORMATO_DATA_AT.format(txt_registo_ate_consulta.getText()) : ""),
                    retornaEstadoSerie(cb_estado_consulta.getSelectedIndex()), retornaMeioProcessamento(cb_meio_processamento_consulta.getSelectedIndex()));

        } else {
            consultaSeries = (ConsultaSeries) objeto;
        }

        String doc = "";
        doc += "<ns0:consultarSeries xmlns:ns0=\"http://at.gov.pt/\">\n";
        if (consultaSeries.getSerie() != null && !consultaSeries.getSerie().isEmpty() && !consultaSeries.getSerie().equals("null")) {
            doc += "<serie>" + consultaSeries.getSerie() + "</serie>\n";
        }
        if (consultaSeries.getTipoSerie() != null && !consultaSeries.getTipoSerie().isEmpty() && !consultaSeries.getTipoSerie().equals("null")) {
            doc += "<tipoSerie>" + consultaSeries.getTipoSerie() + "</tipoSerie>\n";
        }
        if (consultaSeries.getClasseDoc() != null && !consultaSeries.getClasseDoc().isEmpty() && !consultaSeries.getClasseDoc().equals("null")) {
            doc += "<classeDoc>" + consultaSeries.getClasseDoc() + "</classeDoc>\n";
        }
        if (consultaSeries.getTipoDoc() != null && !consultaSeries.getTipoDoc().isEmpty() && !consultaSeries.getTipoDoc().equals("null")) {
            doc += "<tipoDoc>" + consultaSeries.getTipoDoc() + "</tipoDoc>\n";
        }
        if (consultaSeries.getCodValidacaoSerie() != null && !consultaSeries.getCodValidacaoSerie().isEmpty() && !consultaSeries.getCodValidacaoSerie().equals("null")) {
            doc += "<codValidacaoSerie>" + consultaSeries.getCodValidacaoSerie() + "</codValidacaoSerie>\n";
        }
        if (consultaSeries.getDataRegistoDe() != null && !consultaSeries.getDataRegistoDe().isEmpty() && !consultaSeries.getDataRegistoDe().equals("null")) {
            doc += "<dataRegistoDe>" + consultaSeries.getDataRegistoDe() + "</dataRegistoDe>\n";
        }
        if (consultaSeries.getDataRegistoAte() != null && !consultaSeries.getDataRegistoAte().isEmpty() && !consultaSeries.getDataRegistoAte().equals("null")) {
            doc += "<dataRegistoAte>" + consultaSeries.getDataRegistoAte() + "</dataRegistoAte>\n";
        }
        if (consultaSeries.getEstado() != null && !consultaSeries.getEstado().isEmpty() && !consultaSeries.getEstado().equals("null")) {
            doc += "<estado>" + consultaSeries.getEstado() + "</estado>\n";
        }
        if (consultaSeries.getMeioProcessamento() != null && !consultaSeries.getMeioProcessamento().isEmpty() && !consultaSeries.getMeioProcessamento().equals("null")) {
            doc += "<meioProcessamento>" + consultaSeries.getMeioProcessamento() + "</meioProcessamento>\n";
        }
        doc += "</ns0:consultarSeries>\n";

        return doc;
    }

    String geraBodyFinaliza(Object objeto) {
        FinalizaSerie finalizaSerie = null;
        if (objeto == null) {
            String tipoDoc = retornaTipoDoc(cb_doc_finaliza.getSelectedIndex());
            finalizaSerie = new FinalizaSerie(txt_serie_finaliza.getText(), retornaClasseDoc(tipoDoc), tipoDoc,
                    txt_atcud_finaliza.getText(), Integer.parseInt(txt_ultimo_nr_finaliza.getText()), txt_justificacao_finaliza.getText());
        } else {
            finalizaSerie = (FinalizaSerie) objeto;
        }
        String doc = "";
        doc += "<ns0:finalizarSerie xmlns:ns0=\"http://at.gov.pt/\">\n";
        doc += "<serie>" + finalizaSerie.getSerie() + "</serie>\n";
        doc += "<classeDoc>" + finalizaSerie.getClasseDoc() + "</classeDoc>\n";
        doc += "<tipoDoc>" + finalizaSerie.getTipoDoc() + "</tipoDoc>\n";
        doc += "<codValidacaoSerie>" + finalizaSerie.getCodValidacaoSerie() + "</codValidacaoSerie>\n";
        doc += "<seqUltimoDocEmitido>" + finalizaSerie.getSeqUltimoDocEmitido() + "</seqUltimoDocEmitido>\n";
        if (finalizaSerie.getJustificacao() != null && !finalizaSerie.getJustificacao().isEmpty() && !finalizaSerie.getJustificacao().equals("null")) {
            doc += "<justificacao>" + finalizaSerie.getJustificacao() + "</justificacao>\n";
        }
        doc += "</ns0:finalizarSerie>\n";
        return doc;
    }

    String geraBodyAnula(Object objeto) {
        AnulaSeries anulaSeries;
        if (objeto == null) {
            String tipoDoc = retornaTipoDoc(cb_doc_anula.getSelectedIndex());
            anulaSeries = new AnulaSeries(txt_serie_anula.getText(), retornaClasseDoc(tipoDoc), tipoDoc, txt_atcud_anula.getText(), "ER", cb_declaracao_anula.isSelected());
        } else {
            anulaSeries = (AnulaSeries) objeto;
        }
        String doc = "";
        doc += "<ns0:anularSerie xmlns:ns0=\"http://at.gov.pt/\">\n";
        doc += "<serie>" + anulaSeries.getSerie() + "</serie>\n";
        doc += "<classeDoc>" + anulaSeries.getClasseDoc() + "</classeDoc>\n";
        doc += "<tipoDoc>" + anulaSeries.getTipoDoc() + "</tipoDoc>\n";
        doc += "<codValidacaoSerie>" + anulaSeries.getCodValidacaoSerie() + "</codValidacaoSerie>\n";
        doc += "<motivo>" + anulaSeries.getMotivo() + "</motivo>\n";
        doc += "<declaracaoNaoEmissao>" + anulaSeries.isDeclaracaoNaoEmissao() + "</declaracaoNaoEmissao>\n";
        doc += "</ns0:anularSerie>\n";

        return doc;
    }

    String retornaBody(String path) {
        String body = "";
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(path), "ISO-8859-1"));
            String st;
            while ((st = br.readLine()) != null) {
                body += st;
                body += "\n";
            }
        } catch (IOException ex) {
            Logger.getLogger(SoapDialog.class.getName()).log(Level.SEVERE, null, ex);
            int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
            System.exit(0);
        }
        return body;
    }

    String retornaMeioProcessamento(int index) {
        String meioProcessamento = "";
        switch (index) {
            case 1:
                meioProcessamento = "PI";
                break;

            case 2:
                meioProcessamento = "PF";
                break;

            case 3:
                meioProcessamento = "OM";
                break;

            default:
                meioProcessamento = "";
        }
        return meioProcessamento;
    }

    String retornaEstadoSerie(int index) {
        String estado = "";
        switch (index) {
            case 1:
                estado = "A";
                break;

            case 2:
                estado = "N";
                break;

            case 3:
                estado = "F";
                break;

            default:
                estado = "";
        }
        return estado;
    }

    String retornaTipoDoc(int index) {
        String tipoDoc = "";
        switch (index) {
            case 0:
                tipoDoc = "FT";
                break;

            case 1:
                tipoDoc = "FS";
                break;

            case 2:
                tipoDoc = "FR";
                break;

            case 3:
                tipoDoc = "ND";
                break;

            case 4:
                tipoDoc = "NC";
                break;

            case 5:
                tipoDoc = "GR";
                break;

            case 6:
                tipoDoc = "GT";
                break;

            case 7:
                tipoDoc = "GA";
                break;

            case 8:
                tipoDoc = "GC";
                break;

            case 9:
                tipoDoc = "GD";
                break;

            case 10:
                tipoDoc = "CM";
                break;

            case 11:
                tipoDoc = "CC";
                break;

            case 12:
                tipoDoc = "FC";
                break;

            case 13:
                tipoDoc = "FO";
                break;

            case 14:
                tipoDoc = "NE";
                break;

            case 15:
                tipoDoc = "OU";
                break;

            case 16:
                tipoDoc = "OR";
                break;

            case 17:
                tipoDoc = "PF";
                break;

            case 18:
                tipoDoc = "RP";
                break;

            case 19:
                tipoDoc = "RE";
                break;

            case 20:
                tipoDoc = "CS";
                break;

            case 21:
                tipoDoc = "LD";
                break;

            case 22:
                tipoDoc = "RA";
                break;

            case 23:
                tipoDoc = "RC";
                break;

            case 24:
                tipoDoc = "RG";
                break;

            default:
                throw new AssertionError();
        }
        return tipoDoc;
    }

    public static String retornaClasseDoc(String doc) {
        String classeDoc = "";
        switch (doc) {
            case "FT":
            case "FS":
            case "FR":
            case "ND":
            case "NC":
                classeDoc = "SI";
                break;

            case "GR":
            case "GT":
            case "GA":
            case "GC":
            case "GD":
                classeDoc = "MG";
                break;

            case "CM":
            case "CC":
            case "FC":
            case "FO":
            case "NE":
            case "OU":
            case "OR":
            case "PF":
            case "RP":
            case "RE":
            case "CS":
            case "LD":
            case "RA":
                classeDoc = "WD";
                break;

            case "RC":
            case "RG":
                classeDoc = "PY";
                break;

            default:
                classeDoc = "";
                break;
        }
        return classeDoc;
    }

    private void geraXMLResposta(int operacao, String resposta, String output) {
        //resposta = corrigeResposta(resposta);

        MensagemClasse msgClasse = leXMLResposta(operacao, resposta);

        try {
            List<XMLClasse> list = new ArrayList<>();
            File xmlFile = new File(output);
            if (!xmlFile.exists()) {
                xmlFile.createNewFile();
            } else {
                list = leFicheiroXMLExistente(output);
            }
            boolean existe = false;
            if (list.size() > 0) {
                for (XMLClasse xml : list) {
                    if (xml.getTipo_doc().equals(msgClasse.getTipoDoc()) && xml.getNr_serie().equals(msgClasse.getSerie()) && xml.getCod_validacao().equals(msgClasse.getCodValidacaoSerie())) {
                        existe = true;
                    }
                }
            }
            if (!existe) {
                list.add(new XMLClasse(msgClasse.getSerie(), msgClasse.getTipoDoc(), msgClasse.getCodValidacaoSerie(), msgClasse.getDataInicioPrevUtiliz(), msgClasse.getEstado(), msgClasse.getDataEstado(), msgClasse.getMsgResultOper()));

                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                DocumentBuilder db = dbf.newDocumentBuilder();
                Document doc = db.newDocument();

                Element lista_series = doc.createElement("lista_series");
                doc.appendChild(lista_series);

                for (XMLClasse xml : list) {
                    Element serie = doc.createElement("serie");
                    lista_series.appendChild(serie);

                    Element nr_serie = doc.createElement("nr_serie");
                    nr_serie.appendChild(doc.createTextNode(xml.getNr_serie()));
                    serie.appendChild(nr_serie);

                    Element tipo_doc = doc.createElement("tipo_doc");
                    tipo_doc.appendChild(doc.createTextNode(xml.getTipo_doc()));
                    serie.appendChild(tipo_doc);

                    Element cod_validacao = doc.createElement("cod_validacao");
                    cod_validacao.appendChild(doc.createTextNode(xml.getCod_validacao()));
                    serie.appendChild(cod_validacao);

                    Element data_inicio = doc.createElement("data_inicio");
                    data_inicio.appendChild(doc.createTextNode(xml.getData_inicio()));
                    serie.appendChild(data_inicio);

                    Element estado = doc.createElement("estado");
                    estado.appendChild(doc.createTextNode(xml.getEstado()));
                    serie.appendChild(estado);

                    Element data_estado = doc.createElement("data_estado");
                    data_estado.appendChild(doc.createTextNode(xml.getData_estado()));
                    serie.appendChild(data_estado);

                    Element msg_resposta = doc.createElement("msg_resposta");
                    msg_resposta.appendChild(doc.createTextNode(xml.getMsg_resposta()));
                    serie.appendChild(msg_resposta);
                }

                TransformerFactory tf = TransformerFactory.newInstance();
                Transformer t = tf.newTransformer();
                t.setOutputProperty(OutputKeys.INDENT, "yes");
                t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
                DOMSource domSource = new DOMSource(doc);
                StreamResult sr = new StreamResult(new File(output));

                t.transform(domSource, sr);
            }
        } catch (IOException | ParserConfigurationException | TransformerConfigurationException ex) {
            Logger.getLogger(SeriesDialog.class.getName()).log(Level.SEVERE, null, ex);
            int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
            System.exit(0);
        } catch (TransformerException ex) {
            Logger.getLogger(SeriesDialog.class.getName()).log(Level.SEVERE, null, ex);
            int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
            System.exit(0);
        }
    }

    private List<XMLClasse> leFicheiroXMLExistente(String output) {
        List<XMLClasse> xmlList = new ArrayList<>();
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        try {
            //dbf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(output);
            doc.getDocumentElement().normalize();

            NodeList list = doc.getElementsByTagName("serie");
            for (int i = 0; i < list.getLength(); i++) {
                Node node = list.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;

                    String nr_serie = element.getElementsByTagName("nr_serie").item(0).getTextContent();
                    String tipo_doc = element.getElementsByTagName("tipo_doc").item(0).getTextContent();
                    String cod_validacao = element.getElementsByTagName("cod_validacao").item(0).getTextContent();
                    String data_inicio = element.getElementsByTagName("data_inicio").item(0).getTextContent();
                    String estado = element.getElementsByTagName("estado").item(0).getTextContent();
                    String data_estado = element.getElementsByTagName("data_estado").item(0).getTextContent();
                    String msg_resposta = element.getElementsByTagName("msg_resposta").item(0).getTextContent();

                    xmlList.add(new XMLClasse(nr_serie, tipo_doc, cod_validacao, data_inicio, estado, data_estado, msg_resposta));
                }
            }
        } catch (ParserConfigurationException | SAXException | IOException ex) {
            Logger.getLogger(SeriesDialog.class.getName()).log(Level.SEVERE, null, ex);
            int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
            System.exit(0);
        }
        return xmlList;
    }

    private static MensagemClasse leXMLResposta(int tipo, String msg) {
        MensagemClasse msgClasse = null;
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        try {
//            dbf.setFeature("http://javax.xml.XMLConstants/feature/secure-processing", true);
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(new InputSource(new StringReader(msg)));
            doc.getDocumentElement().normalize();
            String operacao = "";
            switch (tipo) {
                case 1:
                    operacao = "registarSerieResp";
                    break;
                case 2:
                    operacao = "consultarSeriesResp";
                    break;
                case 3:
                    operacao = "finalizarSerieResp";
                    break;
                case 4:
                    operacao = "anularSerieResp";
                    break;
                default:
                    break;
            }
            NodeList list = doc.getElementsByTagName(operacao);
            for (int i = 0; i < list.getLength(); i++) {
                Node node = list.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    msgClasse = new MensagemClasse();
                    Element element = (Element) node;
                    NodeList infoSerieList = element.getElementsByTagName("infoSerie");
                    for (int j = 0; j < infoSerieList.getLength(); j++) {
                        Node infoSerie = infoSerieList.item(j);
                        if (infoSerie.getNodeType() == Node.ELEMENT_NODE) {
                            Element infoSerieElement = (Element) infoSerie;
                            String nr_serie = infoSerieElement.getElementsByTagName("serie").item(0).getTextContent();
                            String tipo_serie = infoSerieElement.getElementsByTagName("tipoSerie").item(0).getTextContent();
                            String classe_doc = infoSerieElement.getElementsByTagName("classeDoc").item(0).getTextContent();
                            String tipo_doc = infoSerieElement.getElementsByTagName("tipoDoc").item(0).getTextContent();
                            String num_inicial_seq = infoSerieElement.getElementsByTagName("numInicialSeq").item(0).getTextContent();
                            String data_inicio_prev_utiliz = infoSerieElement.getElementsByTagName("dataInicioPrevUtiliz").item(0).getTextContent();
                            String meio_processamento = infoSerieElement.getElementsByTagName("meioProcessamento").item(0).getTextContent();
                            String num_cert_sw_fatur = infoSerieElement.getElementsByTagName("numCertSWFatur").item(0).getTextContent();
                            String cod_validacao_serie = infoSerieElement.getElementsByTagName("codValidacaoSerie").item(0).getTextContent();
                            String data_registo = infoSerieElement.getElementsByTagName("dataRegisto").item(0).getTextContent();
                            String estado = infoSerieElement.getElementsByTagName("estado").item(0).getTextContent();
                            String data_estado = infoSerieElement.getElementsByTagName("dataEstado").item(0).getTextContent();
                            String nif_comunicou = infoSerieElement.getElementsByTagName("nifComunicou").item(0).getTextContent();

                            msgClasse.setSerie(nr_serie);
                            msgClasse.setTipoSerie(tipo_serie);
                            msgClasse.setClasseDoc(classe_doc);
                            msgClasse.setTipoDoc(tipo_doc);
                            msgClasse.setNumInicialSeq(num_inicial_seq);
                            msgClasse.setDataInicioPrevUtiliz(data_inicio_prev_utiliz);
                            msgClasse.setMeioProcessamento(meio_processamento);
                            msgClasse.setNumCertSWFatur(num_cert_sw_fatur);
                            msgClasse.setCodValidacaoSerie(cod_validacao_serie);
                            msgClasse.setDataRegisto(data_registo);
                            msgClasse.setEstado(estado);
                            msgClasse.setDataEstado(data_estado);
                            msgClasse.setNifComunicou(nif_comunicou);
                        }
                    }
                    NodeList infoResultOperList = element.getElementsByTagName("infoResultOper");
                    for (int j = 0; j < infoResultOperList.getLength(); j++) {
                        Node infoResultOper = infoResultOperList.item(j);
                        if (infoResultOper.getNodeType() == Node.ELEMENT_NODE) {
                            Element infoResultOperElement = (Element) infoResultOper;
                            String codResultOper = infoResultOperElement.getElementsByTagName("codResultOper").item(0).getTextContent();
                            String msgResultOper = infoResultOperElement.getElementsByTagName("msgResultOper").item(0).getTextContent();
                            msgClasse.setCodResultOper(codResultOper);
                            msgClasse.setMsgResultOper(msgResultOper);
                        }
                    }
                    return msgClasse;
                }
            }
        } catch (ParserConfigurationException | SAXException | IOException ex) {
            Logger.getLogger(SeriesDialog.class.getName()).log(Level.SEVERE, null, ex);
            int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
            System.exit(0);
        }
        return null;
    }

    /*private String corrigeResposta(String msg) {
        if (msg.contains("&#233;")) {
            msg = msg.replaceAll("&#233;", "é");
        }
        if (msg.contains("&#231;")) {
            msg = msg.replaceAll("&#231;", "ç");
        }
        if (msg.contains("&#227;")) {
            msg = msg.replaceAll("&#227;", "ã");
        }
        if (msg.contains("&#237;")) {
            msg = msg.replaceAll("&#237;", "í");
        }
        if (msg.contains("&#243;")) {
            msg = msg.replaceAll("&#243;", "ó");
        }
        return msg;
    }*/
    static Key publicKey;
    static byte[] simetricKey;
    static String b64EncryptedPassword, b64EncryptedTimestamp, b64EncryptedSimetricKey, hora;

    public String setSoapMsg(String user, String pass, boolean teste, int tipo, String pathChaveAT, String pathPrivada, String password_cert, boolean timestamp_oal, String path_output, Object objeto) {
        try {

            hora = (timestamp_oal ? getHora() : getTimestamp());

            publicKey = getPublicKeyFromKeystore(pathChaveAT, teste);

            simetricKey = geraChaveSimetrica();

            byte[] encryptedPassword = cypherCredential(simetricKey, pass);
            b64EncryptedPassword = Base64.encodeBytes(encryptedPassword);

            byte[] encryptedTimestamp = cypherCredential(simetricKey, hora);
            b64EncryptedTimestamp = Base64.encodeBytes(encryptedTimestamp);

            byte[] encryptedSimetricKey = cypherRequestKey(publicKey, simetricKey);
            b64EncryptedSimetricKey = Base64.encodeBytes(encryptedSimetricKey);

            //Create connection
            KeyStore ks = KeyStore.getInstance("pkcs12");
            ks.load(new FileInputStream(pathPrivada), password_cert.toCharArray());
            KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
            kmf.init(ks, password_cert.toCharArray());

            SSLContext sslContext = SSLContext.getInstance("TLSv1.2");
            sslContext.init(kmf.getKeyManagers(), null, null);

            String endereco = (teste ? URL_AT_SERIES_TESTE : URL_AT_SERIES);
            String soap_action = "";
            switch (tipo) {
                case 0:
                    soap_action = SOAP_ACTION_SERIES_REGISTA;
                    break;

                case 1:
                    soap_action = SOAP_ACTION_SERIES_CONSULTA;
                    break;

                case 2:
                    soap_action = SOAP_ACTION_SERIES_FINALIZA;
                    break;

                case 3:
                    soap_action = SOAP_ACTION_SERIES_ANULA;
                    break;
            }

            URL url = new URL(endereco);
            HttpsURLConnection con = (HttpsURLConnection) url.openConnection();
            con.setSSLSocketFactory(sslContext.getSocketFactory());

            System.out.println("ENDERECO: " + endereco + "\nSOAP ACTION: " + soap_action);

            String path_xml = "";
            boolean usa_xml = false;

            String postStr = geraRequest(user, path_xml, usa_xml, tipo, objeto);
            con.setRequestMethod("POST");
            con.setRequestProperty("SOAPAction", soap_action);
            con.setUseCaches(false);
            con.setDoOutput(true);

            System.out.println("XML: \n" + tiraAcentos(postStr));
            //Send request
            DataOutputStream wr = new DataOutputStream(con.getOutputStream());

            wr.writeBytes(tiraAcentos(postStr));
            wr.flush();
            wr.close();

            //Get Response
            InputStream is;
            InputStream errorStream;
            int responseCode = con.getResponseCode();
            System.out.println("response: code=" + responseCode);
            if (con.getResponseCode() <= 400) {
                is = con.getInputStream();
            } else {
                /* error from server */
                is = con.getErrorStream();
            }
            // is= connection.getInputStream();
            BufferedReader rd = new BufferedReader(new InputStreamReader(is));
            String line;
            StringBuffer response = new StringBuffer();
            while ((line = rd.readLine()) != null) {
                response.append(line);
                response.append('\n');
            }
            rd.close();
            System.out.println("response: " + new String(response.toString().getBytes("UTF-8"), "Windows-1252"));
            if (responseCode != 200) {
                int res = JOptionPane.showOptionDialog(SeriesDialog.this,
                        "Ocorreu um erro ao realizar o pedido\nCódigo de retorno: " + responseCode,
                        "Erro",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.ERROR_MESSAGE, null, null, null);
                //System.exit(0);

            } else {
                if (path_output != null && !path_output.isEmpty()) {
                    if (tipo == 1) {
                        FileWriter fw = new FileWriter(path_output);
                        fw.write(response.toString());
                        fw.close();
                    } else {
                        return new String(response.toString().getBytes("UTF-8"));
                        //geraXMLResposta(tipo, response.toString(), path_output);
                    }
                }
            }
            /*if (path_output != null && !path_output.isEmpty()) {
                FileWriter fw = new FileWriter(path_output + "\\RespostaAT.xml");
                fw.write(response.toString());
                fw.close();
            }*/
            System.out.println("-----------------------------------------------------------------------");
        } catch (Exception ex) {
            Logger.getLogger(SeriesDialog.class.getName()).log(Level.SEVERE, null, ex);
            int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
            //System.exit(0);
        }
        return "Ocorreu um erro";
    }

    public static byte[] geraChaveSimetrica() {
        try {
            KeyGenerator gen = KeyGenerator.getInstance("AES");
            gen.init(128);
            Key key = gen.generateKey();
            return key.getEncoded();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            System.exit(0);
        }
        return null;
    }

    public static Key getPublicKeyFromKeystore(String path_cert, boolean teste) throws CertificateException, FileNotFoundException, IOException, KeyStoreException, InvalidKeySpecException, NoSuchAlgorithmException {
        KeyStore ks = KeyStore.getInstance("JKS");
        InputStream in = new FileInputStream(path_cert);
        ks.load(in, "programpix".toCharArray());

        Key key = null;
        //if (teste) {
           // key = ks.getCertificate("teste sa acesso (dgita issuing ca1)").getPublicKey();
        //} else {
            key = ks.getCertificate("chave cifra publica at (dgita issuing ca2)").getPublicKey();
        //}

        in.close();

        return key;
    }
    
    public static Key getPublicKeyFromCer(String pathCert) throws CertificateException, IOException {
        // Carregar o certificado do arquivo .cer
        CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
        InputStream in = new FileInputStream(pathCert);
        Certificate certificate = certificateFactory.generateCertificate(in);

        // Extrair a chave pública
        Key publicKey = certificate.getPublicKey();

        in.close();

        return publicKey;
    }

    public static Key getPublicKeyAT(String path_cert) {
        try ( ByteArrayInputStream bais = new ByteArrayInputStream(new FileInputStream(path_cert).readAllBytes())) {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            Collection<?> c = cf.generateCertificates(bais);

            List<Certificate> certList = new ArrayList<>();
            if (c.isEmpty()) {

            } else {
                Iterator<?> i = c.iterator();

                while (i.hasNext()) {
                    certList.add((Certificate) i.next());

                }
            }
            if (certList != null && certList.size() > 0) {
                Key key = null;
                key = certList.get(0).getPublicKey();
                return key;
            }
        } catch (FileNotFoundException ex) {
            Logger.getLogger(SeriesDialog.class.getName()).log(Level.SEVERE, null, ex);
            int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
            System.exit(0);
        } catch (IOException | CertificateException ex) {
            Logger.getLogger(SeriesDialog.class.getName()).log(Level.SEVERE, null, ex);
            int res = JOptionPane.showOptionDialog(null, 
                                "Mensagem:\n"+(ex.getMessage()),
                                "Resposta do pedido",
                                JOptionPane.DEFAULT_OPTION,
                                JOptionPane.ERROR_MESSAGE, null,null,null);
            System.exit(0);
        }
        return null;
    }

    public static byte[] cypherRequestKey(Key publicKey, byte[] requestKey) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException, UnsupportedEncodingException {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        return cipher.doFinal(requestKey);
    }

    public static byte[] cypherCredential(byte[] requestKey, String credential) {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(requestKey, "AES"));
            return cipher.doFinal(credential.getBytes(Charset.forName("UTF-8")));
        } catch (NoSuchAlgorithmException | InvalidKeyException | NoSuchPaddingException | BadPaddingException | IllegalBlockSizeException e) {
            e.printStackTrace();
            int res = JOptionPane.showOptionDialog(null,
                    "Mensagem:\nErro ao cifrar credenciais", 
                    "Resposta do pedido", 
                    JOptionPane.DEFAULT_OPTION, 
                    JOptionPane.ERROR_MESSAGE, null, null, null);
            System.exit(0);
        }
        return null;
    }

    private static final SimpleDateFormat TIMESTAMP_FORMATER = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.S'Z'");

    static {
        TIMESTAMP_FORMATER.setTimeZone(TimeZone.getTimeZone("UTC"));
    }

    static String getTimestamp() throws ParseException {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        return TIMESTAMP_FORMATER.format(c.getTime());
    }

    public static String tiraAcentos(String s) {
        if (s == null) {
            return "";
        }
        String string = s;

        if (string.contains("á")) {
            string = string.replaceAll("á", "a");
        }
        if (string.contains("à")) {
            string = string.replaceAll("à", "a");
        }
        if (string.contains("ã")) {
            string = string.replaceAll("ã", "a");
        }
        if (string.contains("Ã")) {
            string = string.replaceAll("Ã", "A");
        }
        if (string.contains("â")) {
            string = string.replaceAll("â", "a");
        }
        if (string.contains("é")) {
            string = string.replaceAll("é", "e");
        }
        if (string.contains("ê")) {
            string = string.replaceAll("ê", "e");
        }
        if (string.contains("í")) {
            string = string.replaceAll("í", "i");
        }
        if (string.contains("ó")) {
            string = string.replaceAll("ó", "o");
        }
        if (string.contains("õ")) {
            string = string.replaceAll("õ", "o");
        }
        if (string.contains("ô")) {
            string = string.replaceAll("ô", "o");
        }
        if (string.contains("ú")) {
            string = string.replaceAll("ú", "u");
        }
        if (string.contains("ç")) {
            string = string.replaceAll("ç", "c");
        }
        if (string.contains("Ç")) {
            string = string.replaceAll("Ç", "C");
        }
        if (string.contains("Á")) {
            string = string.replaceAll("Á", "A");
        }
        if (string.contains("À")) {
            string = string.replaceAll("À", "A");
        }
        if (string.contains("Ã")) {
            string = string.replaceAll("Ã", "A");
        }
        if (string.contains("Â")) {
            string = string.replaceAll("Â", "A");
        }
        if (string.contains("É")) {
            string = string.replaceAll("É", "E");
        }
        if (string.contains("Ê")) {
            string = string.replaceAll("Ê", "E");
        }
        if (string.contains("Í")) {
            string = string.replaceAll("Í", "I");
        }
        if (string.contains("Ó")) {
            string = string.replaceAll("Ó", "O");
        }
        if (string.contains("Õ")) {
            string = string.replaceAll("Õ", "O");
        }
        if (string.contains("Ú")) {
            string = string.replaceAll("Ú", "U");
        }
        if (string.contains("Ç")) {
            string = string.replaceAll("Ç", "C");
        }
        if (string.contains("º")) {
            string = string.replaceAll("º", "");
        }
        if (string.contains("ª")) {
            string = string.replaceAll("ª", "");
        }
        if (string.contains("&")) {
            string = string.replaceAll("&", "");
        }

        return string;
    }

    static String getHora() throws Exception {
        HttpURLConnection con = (HttpURLConnection) new URL("http://www.oal.ul.pt/HoraLegalOAL/gettime_new.php").openConnection();
        con.setRequestMethod("GET");
        con.setDoOutput(true);
        if (con != null && con.getResponseCode() == 200) {
            BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "utf-8"));
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
            Long unix = Long.parseLong(response.toString().substring(2));

            Date epoch = new Date(unix);
            TIMESTAMP_FORMATER.setTimeZone(TimeZone.getTimeZone("UTC"));
            String date = TIMESTAMP_FORMATER.format(epoch);
            boolean inDs = TimeZone.getTimeZone("UTC").inDaylightTime(epoch);
            if (inDs) {
                TIMESTAMP_FORMATER.setTimeZone(TimeZone.getTimeZone("EST"));
                date = TIMESTAMP_FORMATER.format(epoch);
            }

            return date;
        }
        System.out.println("Não foi possivel ligar ao servidor do Observatório Astronómico de Lisboa.\nA apresentar hora local do PC");
        return getTimestamp();
    }

    public static class RegistaSeries {

        String serie,
                tipoSerie,
                classeDoc,
                tipoDoc;
        int numInicialSeq;
        String dataInicioPrevUtiliz,
                numCertSWFatur;
        String meioProcessamento;

        public RegistaSeries(String serie, String tipoSerie, String classeDoc, String tipoDoc, int numInicialSeq, String dataInicioPrevUtiliz, String numCertSWFatur, String meioProcessamento) {
            this.serie = serie;
            this.tipoSerie = tipoSerie;
            this.classeDoc = classeDoc;
            this.tipoDoc = tipoDoc;
            this.numInicialSeq = numInicialSeq;
            this.dataInicioPrevUtiliz = dataInicioPrevUtiliz;
            this.numCertSWFatur = numCertSWFatur;
            this.meioProcessamento = meioProcessamento;

        }

        public String getSerie() {
            return serie;
        }

        public void setSerie(String serie) {
            this.serie = serie;
        }

        public String getTipoSerie() {
            return tipoSerie;
        }

        public void setTipoSerie(String tipoSerie) {
            this.tipoSerie = tipoSerie;
        }

        public String getClasseDoc() {
            return classeDoc;
        }

        public void setClasseDoc(String classeDoc) {
            this.classeDoc = classeDoc;
        }

        public String getTipoDoc() {
            return tipoDoc;
        }

        public void setTipoDoc(String tipoDoc) {
            this.tipoDoc = tipoDoc;
        }

        public int getNumInicialSeq() {
            return numInicialSeq;
        }

        public void setNumInicialSeq(int numInicialSeq) {
            this.numInicialSeq = numInicialSeq;
        }

        public String getDataInicioPrevUtiliz() {
            return dataInicioPrevUtiliz;
        }

        public void setDataInicioPrevUtiliz(String dataInicioPrevUtiliz) {
            this.dataInicioPrevUtiliz = dataInicioPrevUtiliz;
        }

        public String getNumCertSWFatur() {
            return numCertSWFatur;
        }

        public void setNumCertSWFatur(String numCertSWFatur) {
            this.numCertSWFatur = numCertSWFatur;
        }

        public String getMeioProcessamento() {
            return meioProcessamento;
        }

        public void setMeioProcessamento(String meioProcessamento) {
            this.meioProcessamento = meioProcessamento;
        }

        @Override
        public String toString() {
            return "Series{" + "serie=" + serie + ", tipoSerie=" + tipoSerie + ", classeDoc=" + classeDoc + ", tipoDoc=" + tipoDoc + ", numInicialSeq=" + numInicialSeq + ", dataInicioPrevUtiliz=" + dataInicioPrevUtiliz + ", numCertSWFatur=" + numCertSWFatur + ", meioProcessamento=" + meioProcessamento + '}';
        }

    }

    public static class AnulaSeries {

        String serie,
                classeDoc,
                tipoDoc,
                codValidacaoSerie,
                motivo;
        boolean declaracaoNaoEmissao;

        public AnulaSeries(String serie, String classeDoc, String tipoDoc, String codValidacaoSerie, String motivo, boolean declaracaoNaoEmissao) {
            this.serie = serie;
            this.classeDoc = classeDoc;
            this.tipoDoc = tipoDoc;
            this.codValidacaoSerie = codValidacaoSerie;
            this.motivo = motivo;
            this.declaracaoNaoEmissao = declaracaoNaoEmissao;
        }

        public String getSerie() {
            return serie;
        }

        public void setSerie(String serie) {
            this.serie = serie;
        }

        public String getClasseDoc() {
            return classeDoc;
        }

        public void setClasseDoc(String classeDoc) {
            this.classeDoc = classeDoc;
        }

        public String getTipoDoc() {
            return tipoDoc;
        }

        public void setTipoDoc(String tipoDoc) {
            this.tipoDoc = tipoDoc;
        }

        public String getCodValidacaoSerie() {
            return codValidacaoSerie;
        }

        public void setCodValidacaoSerie(String codValidacaoSerie) {
            this.codValidacaoSerie = codValidacaoSerie;
        }

        public String getMotivo() {
            return motivo;
        }

        public void setMotivo(String motivo) {
            this.motivo = motivo;
        }

        public boolean isDeclaracaoNaoEmissao() {
            return declaracaoNaoEmissao;
        }

        public void setDeclaracaoNaoEmissao(boolean declaracaoNaoEmissao) {
            this.declaracaoNaoEmissao = declaracaoNaoEmissao;
        }

        @Override
        public String toString() {
            return "AnulaSeries{" + "serie=" + serie + ", classeDoc=" + classeDoc + ", tipoDoc=" + tipoDoc + ", codValidacaoSerie=" + codValidacaoSerie + ", motivo=" + motivo + ", declaracaoNaoEmissao=" + declaracaoNaoEmissao + '}';
        }
    }

    public static class FinalizaSerie {

        String serie,
                classeDoc,
                tipoDoc,
                codValidacaoSerie;
        int seqUltimoDocEmitido;
        String justificacao;

        public FinalizaSerie(String serie, String classeDoc, String tipoDoc, String codValidacaoSerie, int seqUltimoDocEmitido, String justificacao) {
            this.serie = serie;
            this.classeDoc = classeDoc;
            this.tipoDoc = tipoDoc;
            this.codValidacaoSerie = codValidacaoSerie;
            this.seqUltimoDocEmitido = seqUltimoDocEmitido;
            this.justificacao = justificacao;
        }

        public String getSerie() {
            return serie;
        }

        public void setSerie(String serie) {
            this.serie = serie;
        }

        public String getClasseDoc() {
            return classeDoc;
        }

        public void setClasseDoc(String classeDoc) {
            this.classeDoc = classeDoc;
        }

        public String getTipoDoc() {
            return tipoDoc;
        }

        public void setTipoDoc(String tipoDoc) {
            this.tipoDoc = tipoDoc;
        }

        public String getCodValidacaoSerie() {
            return codValidacaoSerie;
        }

        public void setCodValidacaoSerie(String codValidacaoSerie) {
            this.codValidacaoSerie = codValidacaoSerie;
        }

        public int getSeqUltimoDocEmitido() {
            return seqUltimoDocEmitido;
        }

        public void setSeqUltimoDocEmitido(int seqUltimoDocEmitido) {
            this.seqUltimoDocEmitido = seqUltimoDocEmitido;
        }

        public String getJustificacao() {
            return justificacao;
        }

        public void setJustificacao(String justificacao) {
            this.justificacao = justificacao;
        }

        @Override
        public String toString() {
            return "FinalizaSerie{" + "serie=" + serie + ", classeDoc=" + classeDoc + ", tipoDoc=" + tipoDoc + ", codValidacaoSerie=" + codValidacaoSerie + ", seqUltimoDocEmitido=" + seqUltimoDocEmitido + ", justificacao=" + justificacao + '}';
        }
    }

    public static class ConsultaSeries {

        String serie,
                tipoSerie,
                classeDoc,
                tipoDoc,
                codValidacaoSerie,
                dataRegistoDe,
                dataRegistoAte,
                estado,
                meioProcessamento;

        public ConsultaSeries(String serie, String tipoSerie, String classeDoc, String tipoDoc, String codValidacaoSerie, String dataRegistoDe, String dataRegistoAte, String estado, String meioProcessamento) {
            this.serie = serie;
            this.tipoSerie = tipoSerie;
            this.classeDoc = classeDoc;
            this.tipoDoc = tipoDoc;
            this.codValidacaoSerie = codValidacaoSerie;
            this.dataRegistoDe = dataRegistoDe;
            this.dataRegistoAte = dataRegistoAte;
            this.estado = estado;
            this.meioProcessamento = meioProcessamento;
        }

        public String getSerie() {
            return serie;
        }

        public void setSerie(String serie) {
            this.serie = serie;
        }

        public String getTipoSerie() {
            return tipoSerie;
        }

        public void setTipoSerie(String tipoSerie) {
            this.tipoSerie = tipoSerie;
        }

        public String getClasseDoc() {
            return classeDoc;
        }

        public void setClasseDoc(String classeDoc) {
            this.classeDoc = classeDoc;
        }

        public String getTipoDoc() {
            return tipoDoc;
        }

        public void setTipoDoc(String tipoDoc) {
            this.tipoDoc = tipoDoc;
        }

        public String getCodValidacaoSerie() {
            return codValidacaoSerie;
        }

        public void setCodValidacaoSerie(String codValidacaoSerie) {
            this.codValidacaoSerie = codValidacaoSerie;
        }

        public String getDataRegistoDe() {
            return dataRegistoDe;
        }

        public void setDataRegistoDe(String dataRegistoDe) {
            this.dataRegistoDe = dataRegistoDe;
        }

        public String getDataRegistoAte() {
            return dataRegistoAte;
        }

        public void setDataRegistoAte(String dataRegistoAte) {
            this.dataRegistoAte = dataRegistoAte;
        }

        public String getEstado() {
            return estado;
        }

        public void setEstado(String estado) {
            this.estado = estado;
        }

        public String getMeioProcessamento() {
            return meioProcessamento;
        }

        public void setMeioProcessamento(String meioProcessamento) {
            this.meioProcessamento = meioProcessamento;
        }

        @Override
        public String toString() {
            return "ConsultaSeries{" + "serie=" + serie + ", tipoSerie=" + tipoSerie + ", classeDoc=" + classeDoc + ", tipoDoc=" + tipoDoc + ", codValidacaoSerie=" + codValidacaoSerie + ", dataRegistoDe=" + dataRegistoDe + ", dataRegistoAte=" + dataRegistoAte + ", estado=" + estado + ", meioProcessamento=" + meioProcessamento + '}';
        }
    }

    public static class DadosAcesso {

        String utilizador,
                password,
                teste,
                path_chave_publica,
                path_chave_privada,
                password_chave_privada,
                path_output;

        public DadosAcesso(String utilizador, String password, String teste, String path_chave_publica, String path_chave_privada, String password_chave_privada, String path_output) {
            this.utilizador = utilizador;
            this.password = password;
            this.teste = teste;
            this.path_chave_publica = path_chave_publica;
            this.path_chave_privada = path_chave_privada;
            this.password_chave_privada = password_chave_privada;
            this.path_output = path_output;
        }

        public String getUtilizador() {
            return utilizador;
        }

        public void setUtilizador(String utilizador) {
            this.utilizador = utilizador;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getTeste() {
            return teste;
        }

        public void setTeste(String teste) {
            this.teste = teste;
        }

        public String getPath_chave_publica() {
            return path_chave_publica;
        }

        public void setPath_chave_publica(String path_chave_publica) {
            this.path_chave_publica = path_chave_publica;
        }

        public String getPath_chave_privada() {
            return path_chave_privada;
        }

        public void setPath_chave_privada(String path_chave_privada) {
            this.path_chave_privada = path_chave_privada;
        }

        public String getPassword_chave_privada() {
            return password_chave_privada;
        }

        public void setPassword_chave_privada(String password_chave_privada) {
            this.password_chave_privada = password_chave_privada;
        }

        public String getPath_output() {
            return path_output;
        }

        public void setPath_output(String path_output) {
            this.path_output = path_output;
        }

        @Override
        public String toString() {
            return "DadosAcesso{" + "utilizador=" + utilizador + ", password=" + password + ", teste=" + teste + ", path_chave_publica=" + path_chave_publica + ", path_chave_privada=" + path_chave_privada + ", password_chave_privada=" + password_chave_privada + ", path_output=" + path_output + '}';
        }

    }

    private static class MensagemClasse {

        String serie,
                tipoSerie,
                classeDoc,
                tipoDoc,
                numInicialSeq,
                dataInicioPrevUtiliz,
                meioProcessamento,
                numCertSWFatur,
                codValidacaoSerie,
                dataRegisto,
                estado,
                dataEstado,
                nifComunicou,
                codResultOper,
                msgResultOper;

        public MensagemClasse() {
        }

        public MensagemClasse(String serie, String tipoSerie, String classeDoc, String tipoDoc, String numInicialSeq, String dataInicioPrevUtiliz, String meioProcessamento, String numCertSWFatur, String codValidacaoSerie, String dataRegisto, String estado, String dataEstado, String nifComunicou, String codResultOper, String msgResultOper) {
            this.serie = serie;
            this.tipoSerie = tipoSerie;
            this.classeDoc = classeDoc;
            this.tipoDoc = tipoDoc;
            this.numInicialSeq = numInicialSeq;
            this.dataInicioPrevUtiliz = dataInicioPrevUtiliz;
            this.meioProcessamento = meioProcessamento;
            this.numCertSWFatur = numCertSWFatur;
            this.codValidacaoSerie = codValidacaoSerie;
            this.dataRegisto = dataRegisto;
            this.estado = estado;
            this.dataEstado = dataEstado;
            this.nifComunicou = nifComunicou;
            this.codResultOper = codResultOper;
            this.msgResultOper = msgResultOper;
        }

        public String getSerie() {
            return serie;
        }

        public void setSerie(String serie) {
            this.serie = serie;
        }

        public String getTipoSerie() {
            return tipoSerie;
        }

        public void setTipoSerie(String tipoSerie) {
            this.tipoSerie = tipoSerie;
        }

        public String getClasseDoc() {
            return classeDoc;
        }

        public void setClasseDoc(String classeDoc) {
            this.classeDoc = classeDoc;
        }

        public String getTipoDoc() {
            return tipoDoc;
        }

        public void setTipoDoc(String tipoDoc) {
            this.tipoDoc = tipoDoc;
        }

        public String getNumInicialSeq() {
            return numInicialSeq;
        }

        public void setNumInicialSeq(String numInicialSeq) {
            this.numInicialSeq = numInicialSeq;
        }

        public String getDataInicioPrevUtiliz() {
            return dataInicioPrevUtiliz;
        }

        public void setDataInicioPrevUtiliz(String dataInicioPrevUtiliz) {
            this.dataInicioPrevUtiliz = dataInicioPrevUtiliz;
        }

        public String getMeioProcessamento() {
            return meioProcessamento;
        }

        public void setMeioProcessamento(String meioProcessamento) {
            this.meioProcessamento = meioProcessamento;
        }

        public String getNumCertSWFatur() {
            return numCertSWFatur;
        }

        public void setNumCertSWFatur(String numCertSWFatur) {
            this.numCertSWFatur = numCertSWFatur;
        }

        public String getCodValidacaoSerie() {
            return codValidacaoSerie;
        }

        public void setCodValidacaoSerie(String codValidacaoSerie) {
            this.codValidacaoSerie = codValidacaoSerie;
        }

        public String getDataRegisto() {
            return dataRegisto;
        }

        public void setDataRegisto(String dataRegisto) {
            this.dataRegisto = dataRegisto;
        }

        public String getEstado() {
            return estado;
        }

        public void setEstado(String estado) {
            this.estado = estado;
        }

        public String getDataEstado() {
            return dataEstado;
        }

        public void setDataEstado(String dataEstado) {
            this.dataEstado = dataEstado;
        }

        public String getNifComunicou() {
            return nifComunicou;
        }

        public void setNifComunicou(String nifComunicou) {
            this.nifComunicou = nifComunicou;
        }

        public String getCodResultOper() {
            return codResultOper;
        }

        public void setCodResultOper(String codResultOper) {
            this.codResultOper = codResultOper;
        }

        public String getMsgResultOper() {
            return msgResultOper;
        }

        public void setMsgResultOper(String msgResultOper) {
            this.msgResultOper = msgResultOper;
        }

        @Override
        public String toString() {
            return "RegistaMensagem{" + "serie=" + serie + ", tipoSerie=" + tipoSerie + ", classeDoc=" + classeDoc + ", numInicialSeq=" + numInicialSeq + ", dataInicioPrevUtiliz=" + dataInicioPrevUtiliz + ", meioProcessamento=" + meioProcessamento + ", numCertSWFatur=" + numCertSWFatur + ", codValidacaoSerie=" + codValidacaoSerie + ", dataRegisto=" + dataRegisto + ", estado=" + estado + ", dataEstado=" + dataEstado + ", nifComunicou=" + nifComunicou + ", codResultOper=" + codResultOper + ", msgResultOper=" + msgResultOper + '}';
        }

    }

    private static class XMLClasse {

        String nr_serie,
                tipo_doc,
                cod_validacao,
                data_inicio,
                estado,
                data_estado,
                msg_resposta;

        public XMLClasse(String nr_serie, String tipo_doc, String cod_validacao, String data_inicio, String estado, String data_estado, String msg_resposta) {
            this.nr_serie = nr_serie;
            this.tipo_doc = tipo_doc;
            this.cod_validacao = cod_validacao;
            this.data_inicio = data_inicio;
            this.estado = estado;
            this.data_estado = data_estado;
            this.msg_resposta = msg_resposta;
        }

        public String getNr_serie() {
            return nr_serie;
        }

        public void setNr_serie(String nr_serie) {
            this.nr_serie = nr_serie;
        }

        public String getTipo_doc() {
            return tipo_doc;
        }

        public void setTipo_doc(String tipo_doc) {
            this.tipo_doc = tipo_doc;
        }

        public String getCod_validacao() {
            return cod_validacao;
        }

        public void setCod_validacao(String cod_validacao) {
            this.cod_validacao = cod_validacao;
        }

        public String getData_inicio() {
            return data_inicio;
        }

        public void setData_inicio(String data_inicio) {
            this.data_inicio = data_inicio;
        }

        public String getEstado() {
            return estado;
        }

        public void setEstado(String estado) {
            this.estado = estado;
        }

        public String getData_estado() {
            return data_estado;
        }

        public void setData_estado(String data_estado) {
            this.data_estado = data_estado;
        }

        public String getMsg_resposta() {
            return msg_resposta;
        }

        public void setMsg_resposta(String msg_resposta) {
            this.msg_resposta = msg_resposta;
        }

        @Override
        public String toString() {
            return "XMLClasse{" + "nr_serie=" + nr_serie + ", tipo_doc=" + tipo_doc + ", cod_validacao=" + cod_validacao + ", data_inicio=" + data_inicio + ", estado=" + estado + ", data_estado=" + data_estado + ", msg_resposta=" + msg_resposta + '}';
        }

    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(SeriesDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
            System.exit(0);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SeriesDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
            System.exit(0);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SeriesDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
            System.exit(0);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SeriesDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
            System.exit(0);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new SeriesDialog().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_chave_at;
    private javax.swing.JButton btn_chave_privada;
    private javax.swing.JButton btn_enviar;
    private javax.swing.JButton btn_output_anula;
    private javax.swing.JButton btn_output_consulta;
    private javax.swing.JButton btn_output_finaliza;
    private javax.swing.JButton btn_output_registo;
    private javax.swing.JButton btn_sair;
    private javax.swing.JButton btn_xml_anula;
    private javax.swing.JButton btn_xml_consulta;
    private javax.swing.JButton btn_xml_finaliza;
    private javax.swing.JButton btn_xml_registo;
    private javax.swing.JComboBox<String> cb_ambiente;
    private javax.swing.JCheckBox cb_declaracao_anula;
    private javax.swing.JComboBox<String> cb_doc_anula;
    private javax.swing.JComboBox<String> cb_doc_consulta;
    private javax.swing.JComboBox<String> cb_doc_finaliza;
    private javax.swing.JComboBox<String> cb_doc_registo;
    private javax.swing.JComboBox<String> cb_estado_consulta;
    private javax.swing.JComboBox<String> cb_meio_processamento_consulta;
    private javax.swing.JCheckBox cb_oal;
    private javax.swing.JComboBox<String> cb_tipo_serie_consulta;
    private javax.swing.JComboBox<String> cb_tipo_serie_registo;
    private javax.swing.JCheckBox cb_xml_anula;
    private javax.swing.JCheckBox cb_xml_consulta;
    private javax.swing.JCheckBox cb_xml_finaliza;
    private javax.swing.JCheckBox cb_xml_registo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTabbedPane painel_operacao;
    private javax.swing.JTextField txt_atcud_anula;
    private javax.swing.JTextField txt_atcud_consulta;
    private javax.swing.JTextField txt_atcud_finaliza;
    private javax.swing.JTextField txt_body_anula;
    private javax.swing.JTextField txt_body_consulta;
    private javax.swing.JTextField txt_body_finaliza;
    private javax.swing.JTextField txt_body_registo;
    private javax.swing.JTextField txt_chave_privada;
    private javax.swing.JTextField txt_chave_publica;
    private javax.swing.JTextField txt_data_inicio_registo;
    private javax.swing.JTextField txt_inicio_serie_registo;
    private javax.swing.JTextField txt_justificacao_finaliza;
    private javax.swing.JTextField txt_nr_cert_registo;
    private javax.swing.JTextField txt_nr_serie_registo;
    private javax.swing.JTextField txt_output_anula;
    private javax.swing.JTextField txt_output_consulta;
    private javax.swing.JTextField txt_output_finaliza;
    private javax.swing.JTextField txt_output_registo;
    private javax.swing.JPasswordField txt_password;
    private javax.swing.JPasswordField txt_password_cert;
    private javax.swing.JTextField txt_registo_ate_consulta;
    private javax.swing.JTextField txt_registo_de_consulta;
    private javax.swing.JTextField txt_serie_anula;
    private javax.swing.JTextField txt_serie_consulta;
    private javax.swing.JTextField txt_serie_finaliza;
    private javax.swing.JTextField txt_ultimo_nr_finaliza;
    private javax.swing.JTextField txt_utilizador;
    // End of variables declaration//GEN-END:variables
}
