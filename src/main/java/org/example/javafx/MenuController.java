package org.example.javafx;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.javafx.db.dals.PedidoDAL;
import org.example.javafx.db.entidades.Pedido;
import org.example.javafx.reports.PedidoReports;

import java.util.List;

public class MenuController {

    @FXML
    void onCadCategoria(ActionEvent event) {

    }

    @FXML
    void onCadMarca(ActionEvent event) {

    }

    @FXML
    void onCadProduto(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(ManeDeliveryFX.class.getResource("tab-produto-view.fxml"));
            Stage stage=new Stage();
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Gerenciamento de produtos");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }



    @FXML
    void onNovoPedido(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(ManeDeliveryFX.class.getResource("novo-pedido-view.fxml"));
            Stage stage=new Stage();
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Cadastro de pedidos");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @FXML
    void onSair(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Sair");
        alert.setHeaderText("Confirmar saída");
        alert.setContentText("Deseja realmente sair do aplicativo?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Platform.exit();
        }

    }

    @FXML
    void onSobre(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sobre...");
        alert.setHeaderText("ManeDeliveryFX");
        alert.setContentText("Desenvolvido por:\nGuilherme Sales\nIgor\nLais\n\nFIPP, 2025");
        alert.showAndWait();

    }

    public void onCadTipoPagamento(ActionEvent actionEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(ManeDeliveryFX.class.getResource("form-tipo-pagamento-view.fxml"));
            Stage stage=new Stage();
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Cadastrar Tipo de Pagamento");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro de Carregamento");
            alert.setHeaderText("Não foi possível abrir o formulário de Tipo de Pagamento.");
            alert.setContentText("Verifique se o arquivo 'form-tipo-pagamento-view.fxml' está no caminho correto.");
            alert.showAndWait();
            throw new RuntimeException(e);
        }
    }

    public void onGerenciarPedido(ActionEvent actionEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(ManeDeliveryFX.class.getResource("gerenciar-pedidos-view.fxml"));

            Stage stage = new Stage();
            Scene scene = new Scene(fxmlLoader.load());

            stage.setTitle("Gerenciar Pedidos Pendentes");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);

            stage.showAndWait();

        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro de Carregamento");
            alert.setHeaderText("Não foi possível abrir a tela de Gerenciamento.");
            alert.setContentText("Verifique se o arquivo 'gerenciar-pedidos-view.fxml' está no caminho correto.");
            alert.showAndWait();
            throw new RuntimeException(e);
        }
    }

    public void onRelatorio(ActionEvent actionEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(ManeDeliveryFX.class.getResource("form-relatorio-view.fxml"));
            Stage stage=new Stage();
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Relatório de Pedidos");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro de Carregamento");
            alert.setHeaderText("Não foi possível abrir o formulário de Relatório.");
            alert.setContentText("Verifique se o arquivo 'form-relatorio-view.fxml' está no caminho correto.");
            alert.showAndWait();
            throw new RuntimeException(e);
        }
    }
}
