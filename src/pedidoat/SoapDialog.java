/*
 * To change this license header, choose License Headers in Pro                @Override
                public Iterator<E> iterator() {
                    throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
                }

                @Override
                public int size() {
                    throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
                }
            }ect Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package pedidoat;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.security.cert.CertificateException;
import java.security.spec.InvalidKeySpecException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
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
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import pt.programpix.pos.Utilitarios.Base64;

/**
 *
 * @author Utilizador
 */
public class SoapDialog extends javax.swing.JDialog {

    String path;
    boolean terminal;
    private static final String URL_AT_IRC = "https://servicos.portaldasfinancas.gov.pt:405/dm22ircws/SubmeterDeclaracaoIRCService";
    private static final String URL_AT_IES = "https://servicos.portaldasfinancas.gov.pt:407/iesws/SubmeterDeclaracaoIESService";
    private static final String URL_AT_IVA = "https://servicos.portaldasfinancas.gov.pt:410/PedidoCobrancaDuvidosa/PedidoCobrancaDuvidosaService";
    private static final String URL_AT_IVA_P = "https://servicos.portaldasfinancas.gov.pt:406/dpivaws/DeclaracaoPeriodicaIVAWebService";
    private static final String URL_AT_ARRENDAMENTO = "https://servicos.portaldasfinancas.gov.pt:409/ws/arrendamento";
    private static final String URL_AT_FATURAS = "https://servicos.portaldasfinancas.gov.pt:400/fews/faturas";
    private static final String URL_AT_GT = "https://servicos.portaldasfinancas.gov.pt:401/sgdtws/documentosTransporte";
    private static final String URL_AT_TAX_FREE = "https://servicos.portaldasfinancas.gov.pt:415/TaxFreeServiceImplService";
    private static final String URL_TESTES_IES = "https://servicos.portaldasfinancas.gov.pt:707/iesws/SubmeterDeclaracaoIESService";
    private static final String URL_TESTES_IRC = "https://servicos.portaldasfinancas.gov.pt:705/dm22ircws/SubmeterDeclaracaoIRCService";
    private static final String URL_TESTES_IVA = "https://servicos.portaldasfinancas.gov.pt:710/PedidoCobrancaDuvidosa/PedidoCobrancaDuvidosaService";
    private static final String URL_TESTES_IVA_P = "https://servicos.portaldasfinancas.gov.pt:706/dpivaws/DeclaracaoPeriodicaIVAWebService";
    private static final String URL_TESTES_ARRENDAMENTO = "https://servicos.portaldasfinancas.gov.pt:709/ws/arrendamento";
    private static final String URL_TESTES_FATURAS = "https://servicos.portaldasfinancas.gov.pt:700/fews/faturas";
    private static final String URL_TESTES_GT = "https://servicos.portaldasfinancas.gov.pt:701/sgdtws/documentosTransporte";
    private static final String URL_TESTES_TAX_FREE = "https://servicos.portaldasfinancas.gov.pt:715/TaxFreeServiceImplService";

    private static final String SOAP_ACTION_IRC = "https://servicos.portaldasfinancas.gov.pt/dm22ircws/SubmeterDeclaracaoIRCService/";
    private static final String SOAP_ACTION_IES = "https://servicos.portaldasfinancas.gov.pt/iesws/SubmeterDeclaracaoIESService/";
    private static final String SOAP_ACTION_IVA = "https://servicos.portaldasfinancas.gov.pt/PedidoCobrancaDuvidosa/";
    private static final String SOAP_ACTION_IVA_P = "https://servicos.portaldasfinancas.gov.pt/dpivaws/DeclaracaoPeriodicaIVAWebService/";
    private static final String SOAP_ACTION_ARRENDAMENTO = "https://servicos.portaldasfinancas.gov.pt/sicau/ws/arrendamento/";
    private static final String SOAP_ACTION_FATURAS = "https://servicos.portaldasfinancas.gov.pt/faturas/RegisterInvoice";
    private static final String SOAP_ACTION_GT = "https://servicos.portaldasfinancas.gov.pt/sgdtws/documentosTransporte/";
    private static final String SOAP_ACTION_TAX_FREE_SUBMISSAO = "http://servicos.portaldasfinancas.gov.pt/eTaxFree/TaxFreeService/TaxFreeSubmission";
    private static final String SOAP_ACTION_TAX_FREE_ANULAR = "http://servicos.portaldasfinancas.gov.pt/eTaxFree/TaxFreeService/TaxFreeAnnulment";
    private static final String SOAP_ACTION_TAX_FREE_CONTIGENCIA = "http://servicos.portaldasfinancas.gov.pt/eTaxFree/TaxFreeService/ContingencySubmission";
    private static final String SOAP_ACTION_TAX_FREE_CERTIFICACAO_FORA = "http://servicos.portaldasfinancas.gov.pt/eTaxFree/TaxFreeService/ForeignCertificationSubmission";
    private static final String SOAP_ACTION_TAX_FREE_VISTO_AT = "http://servicos.portaldasfinancas.gov.pt/eTaxFree/TaxFreeService/DomesticCertificationSubmission";
    private static final String SOAP_ACTION_TAX_FREE_CONSULTA = "http://servicos.portaldasfinancas.gov.pt/eTaxFree/TaxFreeService/TaxFreeCommQuery";
    private static final String SOAP_ACTION_TAX_FREE_PESQUISA = "http://servicos.portaldasfinancas.gov.pt/eTaxFree/TaxFreeService/TaxFreeSearch";
    private static final String SOAP_ACTION_TAX_FREE_CONSULTA_MONTANTE = "http://servicos.portaldasfinancas.gov.pt/eTaxFree/TaxFreeService/RefundQueryByRefundCompany";

    /**
     * Creates new form SoapDialog
     */
    public SoapDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }

    public SoapDialog() {
        super();
        initComponents();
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
        jLabel2 = new javax.swing.JLabel();
        txt_utilizador = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        cb_servico = new javax.swing.JComboBox<>();
        cb_ambiente = new javax.swing.JComboBox<>();
        txt_chave_publica = new javax.swing.JTextField();
        txt_body = new javax.swing.JTextField();
        btn_chave_at = new javax.swing.JButton();
        btn_xml = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txt_output = new javax.swing.JTextField();
        btn_output = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        btn_enviar = new javax.swing.JButton();
        btn_sair = new javax.swing.JButton();
        btn_chave_privada = new javax.swing.JButton();
        txt_chave_privada = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txt_password_cert = new javax.swing.JPasswordField();
        txt_password = new javax.swing.JPasswordField();
        jButton1 = new javax.swing.JButton();
        cb_oal = new javax.swing.JCheckBox();
        btn_series = new javax.swing.JButton();
        cb_menos_hora = new javax.swing.JCheckBox();
        cb_mais_hora = new javax.swing.JCheckBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pedido AT");
        setName("Pedito AT"); // NOI18N

        jLabel1.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel1.setText("Password AT");

        jLabel2.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel2.setText("Utilizador AT");

        jLabel3.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel3.setText("Tipo de Serviço");

        jLabel4.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel4.setText("Tipo de Ambiente");

        cb_servico.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Comunicação IRC", "Comunicação IES", "Comunicação IVA", "Comunicação IVA Periódico", "Comunicação Arrendamento", "Comunicação Faturas", "Comunicação Guias de Transporte", "Submissão de Comunicação e-TaxFree", "Anulação de Comunicação e-TaxFree", "Submissão de Comunicação e-TaxFree de Contigência", "Submissão de Certificação Realizada Noutro País da UE", "Submissão de Certificação Mediante Aposição de Visto pela AT", "Consulta de Comunicação e-TaxFree", "Pesquisa Comunicação e-TaxFree", "Consulta de Montante Exato e Restituir ao Viajante" }));

        cb_ambiente.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Ambiente de Testes", "Ambiente de Produção" }));

        btn_chave_at.setText("Selecionar");
        btn_chave_at.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_chave_atActionPerformed(evt);
            }
        });

        btn_xml.setText("Selecionar");
        btn_xml.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_xmlActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel5.setText("Chave Publica AT");

        jLabel6.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel6.setText("Ficheiro XML");

        jLabel7.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel7.setText("Caminho de Output");

        btn_output.setText("Selecionar");
        btn_output.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_outputActionPerformed(evt);
            }
        });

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

        btn_chave_privada.setText("Selecionar");
        btn_chave_privada.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_chave_privadaActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel8.setText("Chave Privada");

        jLabel9.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel9.setText("Password da Chave Privada");

        jButton1.setText("Testar Timestamp");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        cb_oal.setText("Utilizar timestamp do Observatório Astronómico de Lisboa");

        btn_series.setText("Pedidos Series");
        btn_series.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_seriesActionPerformed(evt);
            }
        });

        cb_menos_hora.setText("-1 Hora");
        cb_menos_hora.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_menos_horaActionPerformed(evt);
            }
        });

        cb_mais_hora.setText("+1 Hora");
        cb_mais_hora.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_mais_horaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btn_series, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.TRAILING))
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jButton1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btn_sair, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btn_enviar, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(txt_chave_privada)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btn_chave_privada, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(cb_ambiente, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cb_servico, javax.swing.GroupLayout.Alignment.TRAILING, 0, 471, Short.MAX_VALUE)
                            .addComponent(txt_utilizador, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txt_output, javax.swing.GroupLayout.DEFAULT_SIZE, 349, Short.MAX_VALUE)
                                    .addComponent(txt_body)
                                    .addComponent(txt_chave_publica))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btn_chave_at, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btn_xml, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btn_output, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addComponent(txt_password_cert)
                            .addComponent(txt_password)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(cb_menos_hora)
                                        .addGap(18, 18, 18)
                                        .addComponent(cb_mais_hora))
                                    .addComponent(cb_oal))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txt_utilizador, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txt_password, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(11, 11, 11)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cb_servico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cb_ambiente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_chave_publica, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_chave_at)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_chave_privada, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_chave_privada)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txt_password_cert, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_body, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_xml)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_output, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_output)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cb_oal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cb_menos_hora)
                    .addComponent(cb_mais_hora))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btn_series)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btn_enviar)
                        .addComponent(jButton1))
                    .addComponent(btn_sair))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_chave_atActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_chave_atActionPerformed
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Certificado", "jks");
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fc.setFileFilter(filter);

        if (fc.showOpenDialog(SoapDialog.this) == JFileChooser.APPROVE_OPTION) {
            txt_chave_publica.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }//GEN-LAST:event_btn_chave_atActionPerformed

    private void btn_xmlActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_xmlActionPerformed
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Ficheiro XML", "xml");
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fc.setFileFilter(filter);

        if (fc.showOpenDialog(SoapDialog.this) == JFileChooser.APPROVE_OPTION) {
            txt_body.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }//GEN-LAST:event_btn_xmlActionPerformed

    private void btn_outputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_outputActionPerformed
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Ficheiro XML", "xml");
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fc.setFileFilter(filter);

        if (fc.showOpenDialog(SoapDialog.this) == JFileChooser.APPROVE_OPTION) {
            txt_output.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }//GEN-LAST:event_btn_outputActionPerformed

    private void btn_enviarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_enviarActionPerformed
        try {
            getHora(cb_menos_hora.isSelected(), cb_mais_hora.isSelected());
        } catch (Exception ex) {
            Logger.getLogger(SoapDialog.class.getName()).log(Level.SEVERE, null, ex);
        }
        if (txt_utilizador.getText().isEmpty() || txt_password.getText().isEmpty() || txt_chave_publica.getText().isEmpty() || txt_chave_privada.getText().isEmpty() || txt_password_cert.getText().isEmpty() || txt_body.getText().isEmpty()) {
            JOptionPane.showMessageDialog(SoapDialog.this, "Campos Obrigatórios\n"
                    + "-Preencher campo de utilizador\n"
                    + "-Preencher campo password\n"
                    + "-Escolher Chave Publica da AT\n"
                    + "-Escolher Chave Privada\n"
                    + "-Preencher campo password da chave privada"
                    + "-Escolher ficheiro com conteudo do <body>\n"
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
            JOptionPane.showMessageDialog(SoapDialog.this, LeitorMensagem.leMensagem(setSoapMsg(txt_utilizador.getText(), password, (cb_ambiente.getSelectedIndex() == 0), cb_servico.getSelectedIndex(),
                    txt_chave_publica.getText(), txt_chave_privada.getText(), password_cert, txt_body.getText(), txt_output.getText(), cb_oal.isSelected(), cb_menos_hora.isSelected(), cb_mais_hora.isSelected())));
        }

    }//GEN-LAST:event_btn_enviarActionPerformed

    private void btn_sairActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_sairActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btn_sairActionPerformed

    private void btn_chave_privadaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_chave_privadaActionPerformed
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Ficheiro PFX", "pfx");
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fc.setFileFilter(filter);

        if (fc.showOpenDialog(SoapDialog.this) == JFileChooser.APPROVE_OPTION) {
            txt_chave_privada.setText(fc.getSelectedFile().getAbsolutePath());
        }
    }//GEN-LAST:event_btn_chave_privadaActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        try {
            System.out.println("Timestamp do OAL: " + SoapDialog.getHora(cb_menos_hora.isSelected(), cb_mais_hora.isSelected()));
            System.out.println("Timestamp do PC: " + SoapDialog.getTimestamp(cb_menos_hora.isSelected(), cb_mais_hora.isSelected()));
        } catch (Exception ex) {
            Logger.getLogger(PedidoAT.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void btn_seriesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_seriesActionPerformed
        SeriesDialog seriesDialog = new SeriesDialog();
        seriesDialog.setVisible(true);
    }//GEN-LAST:event_btn_seriesActionPerformed

    private void cb_menos_horaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_menos_horaActionPerformed
        if (cb_mais_hora.isSelected()) {
            cb_mais_hora.setSelected(false);
        }
    }//GEN-LAST:event_cb_menos_horaActionPerformed

    private void cb_mais_horaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_mais_horaActionPerformed
        if (cb_menos_hora.isSelected()) {
            cb_menos_hora.setSelected(false);
        }
    }//GEN-LAST:event_cb_mais_horaActionPerformed

    public static String geraRequest(String user, String pathBody) {
        String oRequest = "";
        oRequest += "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n";
        oRequest += "<S:Envelope xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:doc=\"https://servicos.portaldasfinancas.gov.pt/sgdtws/documentosTransporte/\">\n";
        oRequest += "<S:Header>\n";
        oRequest += "<wss:Security xmlns:wss=\"http://schemas.xmlsoap.org/ws/2002/12/secext\" xmlns:at=\"http://at.pt/wsp/auth\" xmlns:S=\"http://schemas.xmlsoap.org/soap/envelope/\">\n";
        oRequest += "<wss:UsernameToken>\n";
        oRequest += "<wss:Username>" + user + "</wss:Username>\n";
        oRequest += "<wss:Password>" + b64EncryptedPassword + "</wss:Password>\n";
        oRequest += "<wss:Nonce>" + b64EncryptedSimetricKey + "</wss:Nonce>\n";
        oRequest += "<wss:Created>" + b64EncryptedTimestamp + "</wss:Created>\n";
        oRequest += "</wss:UsernameToken>\n";
        oRequest += "</wss:Security>\n";
        oRequest += "</S:Header>\n";
        oRequest += "" + tiraAcentos(retornaBody(pathBody)).replace('\u00A0', ' ').trim();
        oRequest += "</S:Envelope>";
        return oRequest;
    }

    static Key publicKey;
    static byte[] simetricKey;
    static String b64EncryptedPassword, b64EncryptedTimestamp, b64EncryptedSimetricKey;

    public static String setSoapMsg(String user, String pass, boolean teste, int tipo, String pathChaveAT, String pathPrivada, String password_cert, String pathBody, String pathOutput, boolean timestamp_oal, boolean menos_hora, boolean mais_hora) {
        try {

            publicKey = getPublicKeyFromKeystore(pathChaveAT, teste);

            simetricKey = geraChaveSimetrica();

            byte[] encryptedPassword = cypherCredential(simetricKey, pass);
            b64EncryptedPassword = Base64.encodeBytes(encryptedPassword);

            byte[] encryptedTimestamp = cypherCredential(simetricKey, (timestamp_oal ? getHora(menos_hora, mais_hora) : getTimestamp(menos_hora, mais_hora)));
            b64EncryptedTimestamp = Base64.encodeBytes(encryptedTimestamp);

            byte[] encryptedSimetricKey = cypherRequestKey(publicKey, simetricKey);
            b64EncryptedSimetricKey = Base64.encodeBytes(encryptedSimetricKey);

// 1. Registar o provider atualizado
            if (Security.getProvider("BC") != null) {
                Security.removeProvider("BC");
            }
            Security.insertProviderAt(new BouncyCastleProvider(), 1);

// 2. Carregar o certificado com BouncyCastle
            KeyStore ks = KeyStore.getInstance("PKCS12", "BC");
            try (FileInputStream fis = new FileInputStream(pathPrivada)) {
                ks.load(fis, password_cert.toCharArray());
            }

// [Opcional] Mostrar os aliases disponíveis no certificado
            Enumeration<String> aliases = ks.aliases();
            while (aliases.hasMoreElements()) {
                System.out.println("Alias encontrado no PFX: " + aliases.nextElement());
            }

// 3. Preparar contexto SSL com chave privada
            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(ks, password_cert.toCharArray());

            SSLContext sslContext = SSLContext.getInstance("TLSv1.2");
            sslContext.init(kmf.getKeyManagers(), null, null);

            String endereco = "";
            String soap_action = "";
            switch (tipo) {
                case 0:
                    if (teste) {
                        endereco = URL_TESTES_IRC;
                    } else {
                        endereco = URL_AT_IRC;
                    }
                    soap_action = SOAP_ACTION_IRC;
                    break;

                case 1:
                    if (teste) {
                        endereco = URL_TESTES_IES;
                    } else {
                        endereco = URL_AT_IES;
                    }
                    soap_action = SOAP_ACTION_IES;
                    break;

                case 2:
                    if (teste) {
                        endereco = URL_TESTES_IVA;
                    } else {
                        endereco = URL_AT_IVA;
                    }
                    soap_action = SOAP_ACTION_IVA;
                    break;

                case 3:
                    if (teste) {
                        endereco = URL_TESTES_IVA_P;
                    } else {
                        endereco = URL_AT_IVA_P;
                    }
                    soap_action = SOAP_ACTION_IVA_P;
                    break;

                case 4:
                    if (teste) {
                        endereco = URL_TESTES_ARRENDAMENTO;
                    } else {
                        endereco = URL_AT_ARRENDAMENTO;
                    }
                    soap_action = SOAP_ACTION_ARRENDAMENTO;
                    break;

                case 5:
                    if (teste) {
                        endereco = URL_TESTES_FATURAS;
                    } else {
                        endereco = URL_AT_FATURAS;
                    }
                    soap_action = SOAP_ACTION_FATURAS;
                    break;

                case 6:
                    if (teste) {
                        endereco = URL_TESTES_GT;
                    } else {
                        endereco = URL_AT_GT;
                    }
                    soap_action = SOAP_ACTION_GT;
                    break;

                case 7:
                    if (teste) {
                        endereco = URL_TESTES_TAX_FREE;
                    } else {
                        endereco = URL_AT_TAX_FREE;
                    }
                    soap_action = SOAP_ACTION_TAX_FREE_SUBMISSAO;
                    break;

                case 8:
                    if (teste) {
                        endereco = "";
                    } else {
                        endereco = "";
                    }
                    soap_action = SOAP_ACTION_TAX_FREE_ANULAR;
                    break;

                case 9:
                    if (teste) {
                        endereco = "";
                    } else {
                        endereco = "";
                    }
                    soap_action = SOAP_ACTION_TAX_FREE_CONTIGENCIA;
                    break;

                case 10:
                    if (teste) {
                        endereco = "";
                    } else {
                        endereco = "";
                    }
                    soap_action = SOAP_ACTION_TAX_FREE_CERTIFICACAO_FORA;
                    break;

                case 11:
                    if (teste) {
                        endereco = "";
                    } else {
                        endereco = "";
                    }
                    soap_action = SOAP_ACTION_TAX_FREE_VISTO_AT;
                    break;

                case 12:
                    if (teste) {
                        endereco = "";
                    } else {
                        endereco = "";
                    }
                    soap_action = SOAP_ACTION_TAX_FREE_CONSULTA;
                    break;

                case 13:
                    if (teste) {
                        endereco = "";
                    } else {
                        endereco = "";
                    }
                    soap_action = SOAP_ACTION_TAX_FREE_PESQUISA;
                    break;

                case 14:
                    if (teste) {
                        endereco = "";
                    } else {
                        endereco = "";
                    }
                    soap_action = SOAP_ACTION_TAX_FREE_CONSULTA_MONTANTE;
                    break;

                default:
                    return "";
            }
            URL url = new URL(endereco);
            HttpsURLConnection con = (HttpsURLConnection) url.openConnection();
            con.setSSLSocketFactory(sslContext.getSocketFactory());

            System.out.println("ENDERECO:" + endereco + "\nSOAP:" + soap_action);

            String postStr = geraRequest(user, pathBody);
            con.setRequestMethod("POST");
            con.setRequestProperty("SOAPAction", soap_action);
            //con.setRequestProperty("Content-Type", "text/xml");
            //con.setRequestProperty("Content-Length", String.valueOf(postStr.length()));
            //con.setRequestProperty("Accept", "text/xml");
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
            System.out.println("response: code=" + con.getResponseCode());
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
            System.out.println("response: " + response.toString());
            if (pathOutput != null && !pathOutput.isEmpty()) {
                FileWriter fw = new FileWriter(pathOutput + "\\RespostaAT.xml");
                fw.write(response.toString());
                fw.close();
            }
            System.out.println("-----------------------------------------------------------------------");
            return response.toString();

        } catch (Exception e) {
            System.out.println("error https: " + e.getLocalizedMessage());
            System.out.println("-----------------------------------------------------------------------");

            return null;

        }
    }

    static String retornaBody(String path) {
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
        }
        return body;
    }

    public static byte[] geraChaveSimetrica() {
        try {
            KeyGenerator gen = KeyGenerator.getInstance("AES");
            gen.init(128);
            Key key = gen.generateKey();
            return key.getEncoded();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Key getPublicKeyFromKeystore(String path_cert, boolean teste) throws CertificateException, FileNotFoundException, IOException, KeyStoreException, InvalidKeySpecException, NoSuchAlgorithmException {
        KeyStore ks = KeyStore.getInstance("JKS");
        InputStream in = new FileInputStream(path_cert);
        ks.load(in, "programpix".toCharArray());

        Key key = null;
        //if (teste) {
         //   key = ks.getCertificate("teste sa acesso (dgita issuing ca1)").getPublicKey();
       // } else {
            key = ks.getCertificate("chave cifra publica at (dgita issuing ca2)").getPublicKey();
        //}

        in.close();

        return key;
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
        }
        return null;
    }

    public static final SimpleDateFormat FORMATO_DATA_AT = new SimpleDateFormat("yyyy-MM-dd");

    private static final SimpleDateFormat TIMESTAMP_FORMATER = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.S'Z'");

    static {
        TIMESTAMP_FORMATER.setTimeZone(TimeZone.getTimeZone("UTC"));
    }

    static String getTimestamp(boolean menos_hora, boolean mais_hora) throws ParseException {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        if (menos_hora) {
            c.add(Calendar.HOUR, -1);
        } else if (mais_hora) {
            c.add(Calendar.HOUR, 1);
        }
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
        if (string.contains("è")) {
            string = string.replaceAll("è", "e");
        }
        if (string.contains("ê")) {
            string = string.replaceAll("ê", "e");
        }
        if (string.contains("í")) {
            string = string.replaceAll("í", "i");
        }
        if (string.contains("ì")) {
            string = string.replaceAll("ì", "");
        }
        if (string.contains("î")) {
            string = string.replaceAll("î", "");
        }
        if (string.contains("ó")) {
            string = string.replaceAll("ó", "o");
        }
        if (string.contains("ò")) {
            string = string.replaceAll("ò", "o");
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
        if (string.contains("ù")) {
            string = string.replaceAll("ù", "u");
        }
        if (string.contains("û")) {
            string = string.replaceAll("û", "u");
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
        if (string.contains("È")) {
            string = string.replaceAll("È", "E");
        }
        if (string.contains("Ê")) {
            string = string.replaceAll("Ê", "E");
        }
        if (string.contains("Í")) {
            string = string.replaceAll("Í", "I");
        }
        if (string.contains("Ì")) {
            string = string.replaceAll("Ì", "I");
        }
        if (string.contains("Î")) {
            string = string.replaceAll("Î", "I");
        }
        if (string.contains("Ó")) {
            string = string.replaceAll("Ó", "O");
        }
        if (string.contains("Ò")) {
            string = string.replaceAll("Ò", "O");
        }
        if (string.contains("Õ")) {
            string = string.replaceAll("Õ", "O");
        }
        if (string.contains("Ô")) {
            string = string.replaceAll("Ô", "O");
        }
        if (string.contains("Ú")) {
            string = string.replaceAll("Ú", "U");
        }
        if (string.contains("Ù")) {
            string = string.replaceAll("Ù", "U");
        }
        if (string.contains("Û")) {
            string = string.replaceAll("Û", "U");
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
        if (string.contains("°")) {
            string = string.replaceAll("°", "");
        }
        if (string.contains("&")) {
            string = string.replaceAll("&", "");
        }
        if (string.contains("–")) {
            string = string.replaceAll("–", "-");
        }
        if (string.contains("Ø")) {
            string = string.replaceAll("Ø", "");
        }
        if (string.contains("’")) {
            string = string.replaceAll("’", "");
        }
        return string;
    }

    static String getHora(boolean menos_hora, boolean mais_hora) throws Exception {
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
        return getTimestamp(menos_hora, mais_hora);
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
            java.util.logging.Logger.getLogger(SoapDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SoapDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SoapDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SoapDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>x
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                SoapDialog dialog = new SoapDialog(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_chave_at;
    private javax.swing.JButton btn_chave_privada;
    private javax.swing.JButton btn_enviar;
    private javax.swing.JButton btn_output;
    private javax.swing.JButton btn_sair;
    private javax.swing.JButton btn_series;
    private javax.swing.JButton btn_xml;
    private javax.swing.JComboBox<String> cb_ambiente;
    private javax.swing.JCheckBox cb_mais_hora;
    private javax.swing.JCheckBox cb_menos_hora;
    private javax.swing.JCheckBox cb_oal;
    private javax.swing.JComboBox<String> cb_servico;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JTextField txt_body;
    private javax.swing.JTextField txt_chave_privada;
    private javax.swing.JTextField txt_chave_publica;
    private javax.swing.JTextField txt_output;
    private javax.swing.JPasswordField txt_password;
    private javax.swing.JPasswordField txt_password_cert;
    private javax.swing.JTextField txt_utilizador;
    // End of variables declaration//GEN-END:variables
}
