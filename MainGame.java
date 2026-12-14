package project;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.scene.layout.StackPane;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.event.ActionEvent;
import javafx.scene.layout.VBox;

public class MainGame extends Application{
	
	private StackPane backGround;
	private VBox mainMenu;
	private VBox gameOptions;
	
	@Override
	public void start(Stage primaryStage) {
		Image img = new Image(getClass().getResourceAsStream("/1647573-2662469178.png"));
		BackgroundImage bgImage = new BackgroundImage(
	            img,
	            BackgroundRepeat.NO_REPEAT,
	            BackgroundRepeat.NO_REPEAT,
	            BackgroundPosition.CENTER,
	            new BackgroundSize(100, 100, true, true, false, true)
	    );
		
		Text gameTitle = new Text("GTA VI: THE BALLAD OF PLATONIC JASON\nA ST. THOMAS SUSTAINABILITY PROJECT");
		gameTitle.setFill(Color.CYAN);
		gameTitle.setFont(Font.font(50));
		
		Button start = new Button("Start Game");
		start.setTextFill(Color.CYAN);
		start.setFont(Font.font(50));
		start.setOnAction(this :: startGame);
		
		Text about = new Text("About Sustainability");
		about.setFill(Color.CYAN);
		about.setFont(Font.font(50));
		
		Text quit = new Text("Quit Game");
		quit.setFill(Color.CYAN);
		quit.setFont(Font.font(50));
		
		mainMenu = new VBox(10, gameTitle, start, about, quit);
		mainMenu.setAlignment(Pos.CENTER);
		
		backGround = new StackPane(mainMenu);
		backGround.setBackground(new Background(bgImage));
		
		Scene scene = new Scene(backGround, 800, 800);
		primaryStage.setTitle("Platonic Jason");
        primaryStage.setScene(scene);
        primaryStage.show();
	}
	
	public void startGame (ActionEvent event) {
		Text select = new Text("CHOOSE YOUR MODE");
        select.setFill(Color.CYAN);
        select.setFont(Font.font(50));

        Button single = new Button("Single Player Rampage Mode");
        single.setFont(Font.font(30));
        Button time = new Button("Time-Based Heist Mode");
        time.setFont(Font.font(30));
        Button back = new Button("Back");
        back.setFont(Font.font(30));
        back.setOnAction(e -> backGround.getChildren().setAll(mainMenu));

        gameOptions = new VBox(10, select, single, time, back);
        gameOptions.setAlignment(Pos.CENTER);

        backGround.getChildren().setAll(gameOptions);
    }

    public static void main(String[] args) {
    	launch(args);
    }
} 