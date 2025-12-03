package com.example.magicae;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;

public class TelaJogoMemoria extends AppCompatActivity {

    private GridLayout gameGrid;
    private Button btnVoltar;

    private static final int NUM_COLUMNS = 4;
    private static final int NUM_ROWS = 5;
    private static final int NUM_CARDS = NUM_COLUMNS * NUM_ROWS;

    private ArrayList<MemoryCard> cards;
    private MemoryCard firstSelectedCard = null;
    private MemoryCard secondSelectedCard = null;
    private boolean isChecking = false;
    private int matchedPairs = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_jogo_memoria);


        gameGrid = findViewById(R.id.gameGrid);
        btnVoltar = findViewById(R.id.btnVoltar);


        gameGrid.setColumnCount(NUM_COLUMNS);
        gameGrid.setRowCount(NUM_ROWS);

        btnVoltar.setOnClickListener(v -> navigateToSelectionScreen());

        initializeGame();
    }

    private void initializeGame() {
        int[] faces = {
                R.drawable.a, R.drawable.e, R.drawable.i, R.drawable.o, R.drawable.u,
                R.drawable.a, R.drawable.e, R.drawable.i, R.drawable.o, R.drawable.u // Exemplo, use 10 imagens diferentes
        };

        cards = new ArrayList<>();
        for (int i = 0; i < NUM_CARDS / 2; i++) {
            cards.add(new MemoryCard(faces[i]));
            cards.add(new MemoryCard(faces[i]));
        }

        Collections.shuffle(cards);

        for (final MemoryCard card : cards) {
            ImageView cardView = new ImageView(this);
            card.setCardView(cardView);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 0;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
            params.setMargins(8, 8, 8, 8);
            cardView.setLayoutParams(params);

            cardView.setImageResource(R.drawable.autismo);
            cardView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            cardView.setOnClickListener(this::onCardClicked);

            gameGrid.addView(cardView);
        }
    }


    public void onCardClicked(View view) {
        if (isChecking || !(view instanceof ImageView)) {
            return;
        }

        MemoryCard clickedCard = findCardByView(view);

        if (clickedCard == null || clickedCard.isMatched() || clickedCard.isFaceUp()) {
            return;
        }

        clickedCard.setFaceUp(true);

        if (firstSelectedCard == null) {
            firstSelectedCard = clickedCard;
        } else {
            secondSelectedCard = clickedCard;
            isChecking = true;
            checkForMatch();
        }
    }


    private void checkForMatch() {
        if (firstSelectedCard.getFaceId() == secondSelectedCard.getFaceId()) {
            // É um par!
            firstSelectedCard.setMatched(true);
            secondSelectedCard.setMatched(true);
            matchedPairs++;
            resetSelection();
            checkGameEnd();
        } else {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (firstSelectedCard != null) firstSelectedCard.setFaceUp(false);
                if (secondSelectedCard != null) secondSelectedCard.setFaceUp(false);
                resetSelection();
            }, 1000);
        }
    }

    private void checkGameEnd() {
        if (matchedPairs == (NUM_CARDS / 2)) {
            btnVoltar.setVisibility(View.VISIBLE);
        }
    }

    private void resetSelection() {
        firstSelectedCard = null;
        secondSelectedCard = null;
        isChecking = false;
    }

    private MemoryCard findCardByView(View view) {
        for (MemoryCard card : cards) {
            if (card.getCardView() == view) {
                return card;
            }
        }
        return null;
    }

    private void navigateToSelectionScreen() {
        Intent intent = new Intent(TelaJogoMemoria.this, TelaSelecionar.class);
        startActivity(intent);
        finish();
    }

    private static class MemoryCard {
        private final int faceId;
        private boolean isFaceUp = false;
        private boolean isMatched = false;
        private ImageView cardView;

        MemoryCard(int faceId) {
            this.faceId = faceId;
        }

        public int getFaceId() { return faceId; }
        public boolean isFaceUp() { return isFaceUp; }
        public boolean isMatched() { return isMatched; }
        public ImageView getCardView() { return cardView; }

        public void setCardView(ImageView cardView) { this.cardView = cardView; }
        public void setMatched(boolean matched) { isMatched = matched; }

        public void setFaceUp(boolean faceUp) {
            isFaceUp = faceUp;
            if (cardView != null) {
                cardView.setImageResource(isFaceUp ? faceId : R.drawable.autismo);
            }
        }
    }
}
