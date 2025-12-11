package org.example.javafx;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.stage.Stage;
import org.example.javafx.db.dals.PedidoDAL;
import org.example.javafx.db.entidades.Pedido;
import org.example.javafx.reports.PedidoReports;

import java.time.LocalDate;
import java.util.List;

public class FormRelatorioController {

    @FXML
    private DatePicker dpInicio;

    @FXML
    private DatePicker dpFim;

    @FXML
    void onCancelar(ActionEvent event) {
        Stage st = (Stage) dpInicio.getScene().getWindow();
        st.close();
    }

    @FXML
    void onGerar(ActionEvent event) {
        LocalDate inicio = dpInicio.getValue();
        LocalDate fim = dpFim.getValue();
        if (inicio == null || fim == null) {
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setTitle("Validação");
            a.setHeaderText("Datas obrigatórias");
            a.setContentText("Selecione a data de início e fim do período.");
            a.showAndWait();
            return;
        }
        if (fim.isBefore(inicio)) {
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setTitle("Validação");
            a.setHeaderText("Período inválido");
            a.setContentText("A data fim deve ser igual ou posterior à data início.");
            a.showAndWait();
            return;
        }

        PedidoDAL dal = new PedidoDAL();
        String filtro = "ped_data BETWEEN '" + inicio.toString() + "' AND '" + fim.toString() + "'";
        List<Pedido> pedidos = dal.get(filtro);
        if (pedidos.isEmpty()) {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Nenhum pedido");
            a.setHeaderText("Nenhum pedido encontrado");
            a.setContentText("Não foram encontrados pedidos no período informado.");
            a.showAndWait();
            return;
        }

        // Gerar relatório
        PedidoReports.pedidosPeriodo(pedidos, inicio, fim);

        Stage st = (Stage) dpInicio.getScene().getWindow();
        st.close();
    }
}
