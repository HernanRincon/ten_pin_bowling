package pinbowling.model;

import lombok.Builder;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.math.NumberUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;


@Builder
@NoArgsConstructor
public class ScoreCalculator {

    public Map<String, List<Frame>> calculateScore(Map<String, List<Frame>> framesByPlayers) {
        framesByPlayers.keySet().parallelStream().forEach(name -> {
            List<Frame> frames = framesByPlayers.get(name);
            frames.forEach(frame -> {
                var frameIndex = frames.indexOf(frame);
                if (frameIndex == frames.size() - 1) {
                    int score = calculatedScore(frames, frameIndex);
                    score = score + frames.get(frameIndex - 1).getFinalScore();
                    frame.setFinalScore(score);
                } else {
                    int score = calculatedScore(frames, frameIndex);
                    if (frame.isStrike()) {
                        int index = frameIndex + 1;
                        score = score + streamList(frames, index).limit(2).mapToInt(num -> num).sum();
                        if (frames.get(index).isStrike() && index < frames.size() - 1) {
                            score = score + streamList(frames, frameIndex + 2).toList().getFirst();
                        }
                    } else {
                        if (score == 10) {
                            score = score + streamList(frames, frameIndex + 1).toList().getFirst();
                        }
                    }
                    if (frameIndex > 0) {
                        score = score + frames.get(frameIndex - 1).getFinalScore();
                    }
                    frame.setFinalScore(score);
                }
            });
        });

        return framesByPlayers;
    }

    private Stream<Integer> streamList(List<Frame> frames, int index) {
        return frames.get(index).getPointsPerBall().stream().map(num -> NumberUtils.isCreatable(num) ? Integer.parseInt(num) : 0);
    }

    private int calculatedScore(List<Frame> frames, int index) {
        return streamList(frames, index).mapToInt(num -> (num)).sum();
    }
}
