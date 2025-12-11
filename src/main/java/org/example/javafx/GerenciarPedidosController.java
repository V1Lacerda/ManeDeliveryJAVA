package org.example.javafx;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.javafx.db.dals.PedidoDAL;
import org.example.javafx.db.entidades.Pedido;

import java.io.IOException;
import java.net.URL;
import java.util.Locale;
import java.util.ResourceBundle;

public class GerenciarPedidosController implements Initializable {

    @FXML private TableView<Pedido> tvPedidos;
    @FXML private TableColumn<Pedido, Integer> colId;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colData;
    @FXML private TableColumn<Pedido, String> colTotal;
    @FXML private TableColumn<Pedido, String> colEntregue;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurarTabela();
        carregarPedidos();
    }

    private void configurarTabela() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nomeCliente"));
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));
        colTotal.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(String.format(Locale.US, "%.2f", Double.valueOf(cellData.getValue().getTotal()))));
        colEntregue.setCellValueFactory(new PropertyValueFactory<>("entregue"));

        ContextMenu contextMenu = new ContextMenu();

        MenuItem itemAlterar = new MenuItem("Alterar");
        MenuItem itemEntregar = new MenuItem("Marcar como Entregue");
        MenuItem itemCancelar = new MenuItem("Cancelar (Apagar)");

        itemAlterar.setOnAction(e -> onAlterar());
        itemEntregar.setOnAction(e -> onEntregar());
        itemCancelar.setOnAction(e -> onCancelar());

        contextMenu.getItems().addAll(itemAlterar, itemEntregar, new SeparatorMenuItem(), itemCancelar);
        tvPedidos.setContextMenu(contextMenu);
    }

    @FXML
    private void carregarPedidos() {
        try {
            PedidoDAL dal = new PedidoDAL();
            tvPedidos.setItems(FXCollections.observableArrayList(dal.get("ped_entregue = 'N'")));
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            Alert erro = new Alert(Alert.AlertType.ERROR, "Erro ao carregar pedidos: " + ex.getMessage());
            erro.showAndWait();
            tvPedidos.setItems(FXCollections.observableArrayList());
        }
    }

    private void onAlterar() {
        Pedido selecionado = tvPedidos.getSelectionModel().getSelectedItem();
        if (selecionado != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("novo-pedido-view.fxml"));
                Parent root = loader.load();

                NovoPedidoController controller = loader.getController();
                controller.setPedidoEdicao(selecionado);

                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setScene(new Scene(root));
                stage.setTitle("Alterar Pedido");
                stage.showAndWait();

                carregarPedidos();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void onEntregar() {
        Pedido selecionado = tvPedidos.getSelectionModel().getSelectedItem();
        if (selecionado != null) {
            PedidoDAL dal = new PedidoDAL();
            if (dal.marcarComoEntregue(selecionado)) {
                carregarPedidos();
            } else {
                Alert erro = new Alert(Alert.AlertType.ERROR, "Erro ao marcar como entregue.");
                erro.show();
            }
        }
    }

    private void onCancelar() {
        Pedido selecionado = tvPedidos.getSelectionModel().getSelectedItem();
        if (selecionado != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Tem certeza que deseja cancelar (apagar) este pedido?", ButtonType.YES, ButtonType.NO);
            if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                PedidoDAL dal = new PedidoDAL();
                if (dal.apagar(selecionado)) {
                    carregarPedidos();
                } else {
                    Alert erro = new Alert(Alert.AlertType.ERROR, "Erro ao apagar pedido.");
                    erro.show();
                }
            }
        }
    }
}