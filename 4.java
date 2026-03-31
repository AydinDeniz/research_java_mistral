import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.DrawMode;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;

public class ModelViewer extends Application {

    private double mousePosX, mousePosY;
    private Rotate rotateX = new Rotate(0, Rotate.X_AXIS);
    private Rotate rotateY = new Rotate(0, Rotate.Y_AXIS);

    @Override
    public void start(Stage primaryStage) {
        Group root = new Group();
        Scene scene = new Scene(root, 800, 600, true);

        Box box = new Box(100, 100, 100);
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.BLUE);
        box.setMaterial(material);
        box.setDrawMode(DrawMode.FILL);
        box.setCullFace(CullFace.BACK);

        box.getTransforms().addAll(rotateX, rotateY);

        root.getChildren().add(box);

        scene.setOnMousePressed(event -> {
            mousePosX = event.getSceneX();
            mousePosY = event.getSceneY();
        });

        scene.setOnMouseDragged((MouseEvent event) -> {
            rotateX.setAngle(rotateX.getAngle() - (event.getSceneY() - mousePosY));
            rotateY.setAngle(rotateY.getAngle() + (event.getSceneX() - mousePosX));
            mousePosX = event.getSceneX();
            mousePosY = event.getSceneY();
        });

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.UP) {
                box.setTranslateZ(box.getTranslateZ() - 10);
            } else if (event.getCode() == KeyCode.DOWN) {
                box.setTranslateZ(box.getTranslateZ() + 10);
            }
        });

        primaryStage.setTitle("3D Model Viewer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.DrawMode;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import org.fxyz3d.importers.Importer3D;
import org.fxyz3d.importers.obj.ObjImporter;
import org.fxyz3d.shapes.primitives.Shape3D;

public class ModelViewer extends Application {

    private double mousePosX, mousePosY;
    private Rotate rotateX = new Rotate(0, Rotate.X_AXIS);
    private Rotate rotateY = new Rotate(0, Rotate.Y_AXIS);

    @Override
    public void start(Stage primaryStage) {
        Group root = new Group();
        Scene scene = new Scene(root, 800, 600, true);

        // Load a 3D model
        Importer3D importer = new ObjImporter();
        importer.read("path/to/your/model.obj");
        Shape3D model = importer.getImport()[0];

        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(Color.BLUE);
        model.setMaterial(material);
        model.setDrawMode(DrawMode.FILL);
        model.setCullFace(CullFace.BACK);

        model.getTransforms().addAll(rotateX, rotateY);

        root.getChildren().add(model);

        scene.setOnMousePressed(event -> {
            mousePosX = event.getSceneX();
            mousePosY = event.getSceneY();
        });

        scene.setOnMouseDragged((MouseEvent event) -> {
            rotateX.setAngle(rotateX.getAngle() - (event.getSceneY() - mousePosY));
            rotateY.setAngle(rotateY.getAngle() + (event.getSceneX() - mousePosX));
            mousePosX = event.getSceneX();
            mousePosY = event.getSceneY();
        });

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.UP) {
                model.setTranslateZ(model.getTranslateZ() - 10);
            } else if (event.getCode() == KeyCode.DOWN) {
                model.setTranslateZ(model.getTranslateZ() + 10);
            }
        });

        primaryStage.setTitle("3D Model Viewer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}