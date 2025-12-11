package org.example.javafx;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.example.javafx.db.dals.PedidoDAL;
import org.example.javafx.db.dals.ProdutoDAL;
import org.example.javafx.db.dals.TipoPagamentoDAL;
import org.example.javafx.db.entidades.Pedido;
import org.example.javafx.db.entidades.Produto;
import org.example.javafx.db.entidades.TipoPagamento;
import org.example.javafx.db.util.SingletonDB;
import org.example.javafx.util.MaskFieldUtil;
import org.example.javafx.util.ModalTable;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.ResourceBundle;
import java.util.Locale;
import java.util.List;

public class NovoPedidoController implements Initializable {

    private Produto produto;
    private double totalPedido = 0.0;
    private Pedido pedidoEmEdicao = null; // Para controlar se é novo ou edição

    @FXML public TableView<Pedido.Item> tableView;
    @FXML private Button btProduto;
    @FXML private ComboBox<TipoPagamento> cbTipoPagamento;
    @FXML private TableColumn<Pedido.Item, String> coProduto;
    @FXML private TableColumn<Pedido.Item, String> coQuant;
    @FXML private TableColumn<Pedido.Item, String> coValor;
    @FXML private Label lbTotal;
    @FXML private Spinner<Integer> spQuant;
    @FXML private TextField tfCep;
    @FXML private TextField tfCliente;
    @FXML private TextField tfEndereco;
    @FXML private TextField tfNumero;
    @FXML private TextField tfTelefone;

    @FXML
    void onBuscarCep(KeyEvent event) {
        if(tfCep.getText().length()==9){
            String sjson=consultaCep(tfCep.getText(),"json");
            JSONObject json = new JSONObject(sjson);
            tfEndereco.setText(json.getString("logradouro")+", "+
                    json.getString("bairro")+", "+json.getString("localidade")+"/"+
                    json.getString("uf"));
            Platform.runLater(()->tfNumero.requestFocus());
        }
    }

    @FXML
    void onCancelar(ActionEvent event) {
        if(totalPedido > 0) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setHeaderText("Atenção");
            alert.setContentText("Deseja realmente abandonar o Pedido?");
            if(alert.showAndWait().get() == ButtonType.OK)
                lbTotal.getScene().getWindow().hide();
        } else {
            lbTotal.getScene().getWindow().hide();
        }
    }

    @FXML
    void onConfirmar(ActionEvent event) {
        StringBuilder erros = new StringBuilder();

        if (tfCliente.getText().trim().isEmpty()) {
            erros.append("- O nome do Cliente é obrigatório.\n");
        }
        if (tfTelefone.getText().trim().isEmpty() || tfTelefone.getText().replace("(", "").replace(")", "").replace("-", "").trim().length() < 8) {
            erros.append("- O Telefone do Cliente é obrigatório e deve ser válido.\n");
        }
        if (cbTipoPagamento.getValue() == null) {
            erros.append("- Selecione o Tipo de Pagamento.\n");
        }

        if (tfEndereco.getText().trim().isEmpty() || tfNumero.getText().trim().isEmpty()) {
            erros.append("- Endereço e Número são obrigatórios para a entrega.\n");
        }

        if (tableView.getItems().isEmpty()) {
            erros.append("- O pedido deve conter pelo menos um item.\n");
        }

        if (erros.length() > 0) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Dados Incompletos");
            alert.setHeaderText("Por favor, preencha as informações obrigatórias:");
            alert.setContentText(erros.toString());
            alert.showAndWait();
            return;
        }

        Pedido pedido = (pedidoEmEdicao != null) ? pedidoEmEdicao : new Pedido();

        pedido.setNomeCliente(tfCliente.getText());
        pedido.setFoneCliente(tfTelefone.getText());
        pedido.setLocal(tfEndereco.getText());
        pedido.setNumero(tfNumero.getText());
        pedido.setTipoPagamento(cbTipoPagamento.getValue());
        pedido.setEntregue("N");

        if(pedidoEmEdicao != null) pedido.getItens().clear();

        for(Pedido.Item item : tableView.getItems()) {
            pedido.addItem(item.produto(), item.quantidade());
        }

        pedido.setTotal(totalPedido);

        PedidoDAL dal = new PedidoDAL();
        boolean resultado;

        if (pedido.getId() > 0) {
            resultado = dal.alterar(pedido);
        } else {
            resultado = dal.gravar(pedido);
        }

        if(!resultado) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Erro ao salvar o Pedido");
            alert.setContentText(SingletonDB.getConexao().getMensagemErro());
            alert.showAndWait();
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Pedido salvo com sucesso!");
            alert.showAndWait();
            lbTotal.getScene().getWindow().hide();
        }
    }

    @FXML
    void onApagarProduto(ActionEvent event) {
        Pedido.Item item = tableView.getSelectionModel().getSelectedItem();
        if(item != null) {
            totalPedido -= item.valor();
            lbTotal.setText(String.format(Locale.US, "%.2f", Double.valueOf(totalPedido)));
            tableView.getItems().remove(item);
        }
    }

    @FXML
    void onIncluirProduto(ActionEvent event) {
        if (produto == null) return;

        int qtde = spQuant.getValue();
        double valorItem = produto.getPreco() * qtde;

        Pedido.Item itemExistente = null;
        for (Pedido.Item it : tableView.getItems()) {
            if (it.produto().getId() == produto.getId()) {
                itemExistente = it;
                break;
            }
        }

        if (itemExistente != null) {
            int novaQtde = itemExistente.quantidade() + qtde;
            double novoValorTotal = novaQtde * produto.getPreco();

            tableView.getItems().remove(itemExistente);

            Pedido.Item itemAtualizado = new Pedido.Item(produto, novaQtde, novoValorTotal);
            tableView.getItems().add(itemAtualizado);
        } else {
            Pedido.Item novoItem = new Pedido.Item(produto, qtde, valorItem);
            tableView.getItems().add(novoItem);
        }

        atualizarTotalGeral();

        produto = null;
        btProduto.setText("Selecione um produto...");
        spQuant.getValueFactory().setValue(Integer.valueOf(1));
        btProduto.requestFocus();
    }

    @FXML
    void onSelProduto(ActionEvent event) {
        ModalTable mt = new ModalTable(new ProdutoDAL().get(""), new String[]{"id","nome","preco"}, "nome");
        Stage stage = new Stage();
        stage.setScene(new Scene(mt));
        stage.setWidth(600); stage.setHeight(480); stage.initStyle(StageStyle.UNDECORATED);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();

        produto = (Produto) mt.getSelecionado();
        if (produto != null) {
            btProduto.setText(produto.getNome());
        }
    }

    private void atualizarTotalGeral() {
        totalPedido = 0;
        for (Pedido.Item item : tableView.getItems()) {
            totalPedido += item.valor();
        }
        lbTotal.setText(String.format(Locale.US, "%.2f", Double.valueOf(totalPedido)));
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        spQuant.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        MaskFieldUtil.cepField(tfCep);
        MaskFieldUtil.foneField(tfTelefone);

        coProduto.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().produto().getNome()));
        coQuant.setCellValueFactory(cellData -> new SimpleStringProperty("" + cellData.getValue().quantidade()));
        coValor.setCellValueFactory(cellData -> new SimpleStringProperty(String.format(Locale.US, "%.2f", Double.valueOf(cellData.getValue().valor()))));

        carregarCB();
    }

    private void carregarCB() {
        try {
            TipoPagamentoDAL dal = new TipoPagamentoDAL();
            List<TipoPagamento> tipos = dal.get("");
            cbTipoPagamento.setItems(FXCollections.observableArrayList(tipos));

            if (tipos == null || tipos.isEmpty()) {
                String msg = SingletonDB.getConexao() != null ? SingletonDB.getConexao().getMensagemErro() : "Conexão não inicializada";
                if (msg != null && !msg.isEmpty()) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Erro ao carregar Tipos de Pagamento: " + msg);
                    alert.showAndWait();
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Erro ao carregar Tipos de Pagamento: " + ex.getMessage());
            alert.showAndWait();
            cbTipoPagamento.setItems(FXCollections.observableArrayList());
        }
    }

    // Método para receber dados da tela de gerenciamento (Alterar)
    public void setPedidoEdicao(Pedido pedido) {
        this.pedidoEmEdicao = pedido;
        tfCliente.setText(pedido.getNomeCliente());
        tfTelefone.setText(pedido.getFoneCliente());
        tfEndereco.setText(pedido.getLocal());
        tfNumero.setText(pedido.getNumero());
        // Se houver campo CEP no objeto Pedido, setar aqui.
        cbTipoPagamento.setValue(pedido.getTipoPagamento());

        // Preencher tabela
        tableView.getItems().clear();
        for (Pedido.Item item : pedido.getItens()) {
            // Recria o item calculando o valor total correto caso não venha do banco
            double valorTotalItem = item.produto().getPreco() * item.quantidade();
            tableView.getItems().add(new Pedido.Item(item.produto(), item.quantidade(), valorTotalItem));
        }
        atualizarTotalGeral();
    }

    public static String consultaCep(String cep, String formato) {
        // Mantido igual ao original
        StringBuffer dados = new StringBuffer();
        try {
            URL url = new URL("https://viacep.com.br/ws/"+ cep + "/"+formato+"/");
            URLConnection con = url.openConnection();
            con.setDoInput(true);
            con.setDoOutput(true);
            con.setAllowUserInteraction(false);
            InputStream in = con.getInputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            String s = "";
            while (null != (s = br.readLine()))
                dados.append(s);
            br.close();
        } catch (Exception ex) {
            System.out.println(ex);
        }
        return dados.toString();
    }
}