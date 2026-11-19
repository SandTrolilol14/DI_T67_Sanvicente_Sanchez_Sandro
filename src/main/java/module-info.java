module es.medac.sandtrolilol14.gymfit {
    requires javafx.controls;
    requires javafx.fxml;

    // FXMLLoader accede a los campos @FXML del controlador y
    // PropertyValueFactory (javafx.base) a los getters de Socio, ambos por reflexion
    opens es.medac.sandtrolilol14.gymfit to javafx.fxml, javafx.base;
    exports es.medac.sandtrolilol14.gymfit;
}
