package org.example.javafx;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.javafx.db.dals.TipoPagamentoDAL;
import org.example.javafx.db.entidades.TipoPagamento;

public class FormTipoPagamentoController {

    @FXML
    private TextField tfNome;

    @FXML
    private TextField tfId;

    @FXML
    private Button btnSalvar;

    @FXML
    private Button btnCancelar;

    @FXML
    void onCancelar(ActionEvent event) {
        Stage st = (Stage) tfNome.getScene().getWindow();
        st.close();
    }

    @FXML
    void onSalvar(ActionEvent event) {
        String nome = tfNome.getText() == null ? "" : tfNome.getText().trim();
        if (nome.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validação");
            alert.setHeaderText("Nome obrigatório");
            alert.setContentText("Informe o nome do tipo de pagamento.");
            alert.showAndWait();
            return;
        }

        TipoPagamentoDAL dal = new TipoPagamentoDAL();
        TipoPagamento tp = new TipoPagamento();
        tp.setNome(nome);

        boolean ok;
        try {
            if (tfId.getText() != null && !tfId.getText().isEmpty()) {
                tp.setId(Integer.parseInt(tfId.getText()));
                ok = dal.alterar(tp);
            } else {
                ok = dal.gravar(tp);
            }

            if (ok) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Sucesso");
                alert.setHeaderText("Tipo de pagamento salvo");
                alert.setContentText("O tipo de pagamento foi salvo com sucesso.");
                alert.showAndWait();
                Stage st = (Stage) tfNome.getScene().getWindow();
                st.close();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erro");
                alert.setHeaderText("Falha ao salvar");
                alert.setContentText("Verifique a conexão com o banco de dados e tente novamente.");
                alert.showAndWait();
            }
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro");
            alert.setHeaderText("Exceção ao salvar");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}
