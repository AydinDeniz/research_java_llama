import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.DrawMode;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;
import javafx.scene.transform.Rotate;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ResourceBundle;

public class ModelViewer extends Application {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;

    private Group root;
    private SubScene subScene;
    private PerspectiveCamera camera;
    private Rotate rotateX;
    private Rotate rotateY;
    private double startX;
    private double startY;
    private double startRotateX;
    private double startRotateY;

    @Override
    public void start(Stage primaryStage) {
        root = new Group();
        subScene = new SubScene(root, WIDTH, HEIGHT, true, SceneAntialiasing.BALANCED);
        camera = new PerspectiveCamera(true);
        camera.setTranslateX(0);
        camera.setTranslateY(0);
        camera.setTranslateZ(-5);
        subScene.setCamera(camera);
        BorderPane borderPane = new BorderPane();
        borderPane.setCenter(subScene);
        Scene scene = new Scene(borderPane);
        scene.setOnMousePressed(event -> {
            startX = event.getSceneX();
            startY = event.getSceneY();
            startRotateX = rotateX.getAngle();
            startRotateY = rotateY.getAngle();
        });
        scene.setOnMouseDragged(event -> {
            rotateX.setAngle(startRotateX + (event.getSceneY() - startY));
            rotateY.setAngle(startRotateY + (event.getSceneX() - startX));
        });
        scene.setOnScroll(event -> camera.setTranslateZ(camera.getTranslateZ() + event.getDeltaY()));
        primaryStage.setScene(scene);
        primaryStage.show();
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("OBJ files", "*.obj"));
        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            try {
                loadModel(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadModel(File file) throws IOException {
        TriangleMesh mesh = new TriangleMesh();
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] bytes = IOUtils.toByteArray(fis);
            FloatBuffer vertices = ByteBuffer.wrap(bytes).order(ByteOrder.nativeOrder()).asFloatBuffer();
            float[] points = new float[vertices.remaining()];
            vertices.get(points);
            mesh.getPoints().setAll(points);
            mesh.getTexCoords().setAll(0, 0);
            int[] faces = new int[points.length / 3];
            for (int i = 0; i < faces.length; i++) {
                faces[i] = i;
            }
            mesh.getFaces().setAll(faces);
        }
        MeshView meshView = new MeshView(mesh);
        meshView.setMaterial(new PhongMaterial());
        meshView.setDrawMode(DrawMode.LINE);
        rotateX = new Rotate(0, 0, 0, 0, Rotate.X_AXIS);
        rotateY = new Rotate(0, 0, 0, 0, Rotate.Y_AXIS);
        meshView.getTransforms().addAll(rotateX, rotateY);
        root.getChildren().add(meshView);
    }

    public static void main(String[] args) {
        launch(args);
    }
}