package com.vera.styling.service;

import com.vera.styling.domain.AvoidCategory;
import com.vera.styling.domain.BodyTrait;
import com.vera.styling.domain.CandidateItem;
import com.vera.styling.domain.Fit;
import com.vera.styling.domain.Localized;
import com.vera.styling.domain.LookSlot;
import com.vera.styling.domain.LookTemplate;
import com.vera.styling.domain.Tone;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

import static com.vera.styling.domain.AvoidCategory.DENIM;
import static com.vera.styling.domain.AvoidCategory.HEELS;
import static com.vera.styling.domain.AvoidCategory.KNIT;
import static com.vera.styling.domain.AvoidCategory.SKIRT;
import static com.vera.styling.domain.AvoidCategory.WIDE;
import static com.vera.styling.domain.BodyTrait.BALANCED;
import static com.vera.styling.domain.BodyTrait.CURVY;
import static com.vera.styling.domain.BodyTrait.FULL;
import static com.vera.styling.domain.BodyTrait.PETITE;
import static com.vera.styling.domain.BodyTrait.SLIM;
import static com.vera.styling.domain.BodyTrait.TALL;

/**
 * Curated looks and their candidate garments. Within a slot, the first candidate wins ties.
 * Prices are demo values in KRW.
 */
@Component
public class LookCatalog {

    private static final List<LookTemplate> LOOKS = List.of(
            new LookTemplate(
                    0,
                    "LOOK 01 · MODERN OFFICE",
                    "Tailored",
                    List.of(0, 2),
                    "/images/look-01-modern-office.jpg",
                    new Localized("모던 오피스", "Modern Office"),
                    new Localized("모던 오피스 AI 추천 코디 룩북", "Modern Office AI recommended lookbook"),
                    new Localized(
                            "구조감 있는 아우터와 정돈된 하의를 매치해 지적이고 부드러운 오피스 룩을 완성했습니다.",
                            "a structured outer layer paired with clean, polished bottoms creates a refined yet approachable office look."),
                    new Localized(
                            "이너는 하의 안으로 가볍게 넣어 허리선을 높여주고, 아우터 소매를 한 번 걷어 손목을 드러내면 전체 비율이 훨씬 경쾌해 보입니다. 슈즈는 앞코가 둥글지 않은 스퀘어 토 로퍼를 추천합니다.",
                            "Lightly tuck your top into the bottoms to raise the waistline, and roll the outer cuffs once to show your wrists for a lighter proportion. Square-toe loafers finish the look cleanly."),
                    List.of(
                            new LookSlot("OUTER", List.of(
                                    item(Fit.RELAXED, Tone.WARM, Set.of(TALL, BALANCED), Set.of(), 189000,
                                            "세미 오버핏 울 블레이저", "과하지 않은 드롭 숄더와 힙을 살짝 덮는 기장으로 상체 비율을 깔끔하게 정돈합니다.", "오트밀",
                                            "Semi-Oversized Wool Blazer", "Subtle dropped shoulders and a hip-skimming length cleanly frame your upper-body proportions.", "Oatmeal"),
                                    item(Fit.SLIM, Tone.DARK, Set.of(PETITE, CURVY), Set.of(), 159000,
                                            "크롭 테일러드 재킷", "허리 위에서 끝나는 짧은 기장이 허리선을 높여 하체를 길어 보이게 합니다.", "차콜",
                                            "Cropped Tailored Jacket", "A cropped length that ends above the waist raises the waistline and lengthens the legs.", "Charcoal"),
                                    item(Fit.REGULAR, Tone.COOL, Set.of(TALL, FULL), Set.of(), 219000,
                                            "롱 싱글 울 블레이저", "엉덩이를 덮는 긴 기장과 일자 라인이 세로 흐름을 만들어 실루엣을 슬림하게 정리합니다.", "네이비",
                                            "Longline Single-Breasted Blazer", "A hip-covering length and straight line create a vertical flow that streamlines the silhouette.", "Navy"))),
                            new LookSlot("TOP", List.of(
                                    item(Fit.REGULAR, Tone.SOFT, Set.of(BALANCED, SLIM), Set.of(KNIT), 69000,
                                            "아이보리 파인 리브 니트", "목선이 답답해 보이지 않는 보트넥 라인으로 얼굴 톤을 한층 화사하게 밝혀줍니다.", "아이보리",
                                            "Ivory Fine-Ribbed Knit", "An airy boat neckline keeps the collar area open and brightens your complexion.", "Ivory"),
                                    item(Fit.REGULAR, Tone.WARM, Set.of(PETITE, CURVY, FULL), Set.of(), 79000,
                                            "샴페인 V넥 블라우스", "깊지 않은 V넥이 목선을 길게 빼주고 은은한 광택이 얼굴을 환하게 밝혀줍니다.", "샴페인",
                                            "Champagne V-Neck Blouse", "A modest V-neck elongates the neckline while a soft sheen brightens your face.", "Champagne"),
                                    item(Fit.SLIM, Tone.COOL, Set.of(SLIM, TALL), Set.of(), 39000,
                                            "그레이 하이넥 저지 톱", "몸을 매끄럽게 감싸는 하이넥이 아우터 안에서 깔끔한 레이어링을 만들어 줍니다.", "그레이",
                                            "Grey High-Neck Jersey Top", "A smooth high neck layers cleanly under outerwear for a sleek finish.", "Grey"))),
                            new LookSlot("BOTTOM", List.of(
                                    item(Fit.RELAXED, Tone.DARK, Set.of(TALL, CURVY, FULL), Set.of(WIDE), 99000,
                                            "핀턱 와이드 슬랙스", "발등을 살짝 덮는 롱 기장과 세로 주름이 하체 라인을 길고 곧게 연출합니다.", "차콜",
                                            "Pintuck Wide-Leg Trousers", "A full-length drape over the instep and vertical pleats elongate and streamline the leg line.", "Charcoal"),
                                    item(Fit.REGULAR, Tone.WARM, Set.of(PETITE, BALANCED, SLIM), Set.of(), 89000,
                                            "하이웨이스트 테이퍼드 슬랙스", "높은 허리선과 발목으로 갈수록 좁아지는 라인이 다리를 길고 가벼워 보이게 합니다.", "에스프레소",
                                            "High-Waist Tapered Trousers", "A high rise and gently narrowing leg make the legs look longer and lighter.", "Espresso"),
                                    item(Fit.SLIM, Tone.COOL, Set.of(CURVY, BALANCED), Set.of(SKIRT), 79000,
                                            "그레이 펜슬 미디 스커트", "허리부터 무릎 아래까지 매끄럽게 떨어지는 라인이 곡선 실루엣을 단정하게 살려줍니다.", "그레이",
                                            "Grey Pencil Midi Skirt", "A smooth line from waist to below the knee neatly highlights a curved silhouette.", "Grey")))
                    )
            ),
            new LookTemplate(
                    1,
                    "LOOK 02 · WEEKEND MINIMAL",
                    "Relaxed",
                    List.of(0, 1),
                    "/images/look-02-weekend-minimal.jpg",
                    new Localized("위켄드 미니멀", "Weekend Minimal"),
                    new Localized("위켄드 미니멀 AI 추천 코디 룩북", "Weekend Minimal AI recommended lookbook"),
                    new Localized(
                            "주말 외출에 어울리는 편안한 소재와 내추럴한 컬러로 힘을 뺀 듯 세련된 무드를 연출했습니다.",
                            "relaxed fabrics and natural tones deliver an effortless, polished weekend mood."),
                    new Localized(
                            "상의 앞여밈을 자연스럽게 열고 앞부분만 하의 안으로 살짝 넣는 프렌치 턱으로 연출하면 편안하면서도 비율이 무너지지 않습니다.",
                            "Leave the front slightly open and try a relaxed French tuck at the front — comfortable without losing waist definition."),
                    List.of(
                            new LookSlot("TOP", List.of(
                                    item(Fit.RELAXED, Tone.WARM, Set.of(SLIM, TALL, BALANCED), Set.of(), 79000,
                                            "샌드 워시드 린넨 셔츠", "통기성이 좋은 내추럴 린넨 소재가 자연스러운 주름과 여유 있는 핏을 만듭니다.", "샌드 베이지",
                                            "Sand Washed Linen Shirt", "Breathable natural linen delivers effortless texture and a relaxed, flattering drape.", "Sand Beige"),
                                    item(Fit.SLIM, Tone.SOFT, Set.of(PETITE, CURVY), Set.of(KNIT), 59000,
                                            "크롭 코튼 카디건", "짧은 기장과 몸에 맞는 핏이 상체를 컴팩트하게 정리해 비율을 높여줍니다.", "크림",
                                            "Cropped Cotton Cardigan", "A short length and close fit keep the upper body compact for a higher proportion.", "Cream"),
                                    item(Fit.RELAXED, Tone.COOL, Set.of(FULL, TALL), Set.of(), 49000,
                                            "네이비 스트라이프 오버 셔츠", "세로 스트라이프가 시선을 위아래로 이끌어 여유 있는 핏에서도 날씬해 보입니다.", "네이비",
                                            "Navy Striped Overshirt", "Vertical stripes draw the eye up and down, keeping a relaxed fit looking lean.", "Navy"))),
                            new LookSlot("BOTTOM", List.of(
                                    item(Fit.REGULAR, Tone.SOFT, Set.of(BALANCED, PETITE, TALL), Set.of(DENIM), 89000,
                                            "에크루 스트레이트 데님", "허벅지부터 발목까지 일자로 떨어지는 스트레이트 핏이 다리 라인을 매끄럽게 보정합니다.", "에크루",
                                            "Ecru Straight-Leg Denim", "A clean straight cut from thigh to ankle smooths and lengthens your leg line.", "Ecru"),
                                    item(Fit.RELAXED, Tone.DARK, Set.of(CURVY, FULL, TALL), Set.of(WIDE), 69000,
                                            "차콜 와이드 코튼 팬츠", "허리부터 여유 있게 떨어지는 와이드 핏이 하체 라인을 자연스럽게 커버합니다.", "차콜",
                                            "Charcoal Wide Cotton Trousers", "A roomy wide leg falling from the waist naturally skims the lower body.", "Charcoal"),
                                    item(Fit.REGULAR, Tone.WARM, Set.of(SLIM, PETITE), Set.of(SKIRT), 65000,
                                            "카멜 플리츠 미디 스커트", "움직임에 따라 퍼지는 플리츠가 하체에 볼륨을 더하고 경쾌한 인상을 줍니다.", "카멜",
                                            "Camel Pleated Midi Skirt", "Pleats that swing with movement add lower-body volume and a light, playful feel.", "Camel"))),
                            new LookSlot("SHOES", List.of(
                                    item(null, Tone.WARM, Set.of(BALANCED, TALL, CURVY), Set.of(), 129000,
                                            "에스프레소 스웨이드 로퍼", "밝은 상하의에 딥 브라운 컬러로 무게감을 잡아주어 전체 룩을 안정감 있게 마무리합니다.", "에스프레소",
                                            "Espresso Suede Loafers", "Rich deep brown anchors the light tonal palette for a grounded, polished finish.", "Espresso"),
                                    item(null, Tone.SOFT, Set.of(PETITE, SLIM, FULL), Set.of(), 99000,
                                            "화이트 레더 스니커즈", "깨끗한 화이트 컬러가 룩 전체를 가볍게 만들어 캐주얼한 무드를 완성합니다.", "화이트",
                                            "White Leather Sneakers", "Clean white keeps the whole look light and completes a casual mood.", "White"),
                                    item(null, Tone.COOL, Set.of(TALL, FULL), Set.of(), 49000,
                                            "그레이 캔버스 슬립온", "발등이 낮은 슬립온이 편안하면서도 군더더기 없는 실루엣을 만듭니다.", "라이트 그레이",
                                            "Grey Canvas Slip-Ons", "Low-cut slip-ons stay comfortable while keeping the silhouette clean.", "Light Grey")))
                    )
            ),
            new LookTemplate(
                    2,
                    "LOOK 03 · EVENING DATE",
                    "Evening",
                    List.of(0, 1),
                    "/images/look-03-evening-date.jpg",
                    new Localized("이브닝 데이트", "Evening Date"),
                    new Localized("이브닝 데이트 AI 추천 코디 룩북", "Evening Date AI recommended lookbook"),
                    new Localized(
                            "유연하게 흐르는 소재와 은은한 광택으로 저녁 약속에 어울리는 우아한 분위기를 강조했습니다.",
                            "fluid fabrics and a soft sheen highlight an elegant mood made for evening plans."),
                    new Localized(
                            "골드 톤의 작은 이어링과 슬림한 체인 백을 더해 포인트를 주세요. 상·하의 컬러 대비를 줄이면 한층 우아한 무드가 됩니다.",
                            "Add small gold-tone earrings and a slim chain bag as accents. Keeping contrast between top and bottom low makes the mood even more elegant."),
                    List.of(
                            new LookSlot("TOP", List.of(
                                    item(Fit.RELAXED, Tone.WARM, Set.of(SLIM, BALANCED, CURVY), Set.of(), 89000,
                                            "에스프레소 드레이프 블라우스", "자연스러운 넥라인 드레이프가 상체를 여리하고 우아하게 감싸줍니다.", "에스프레소",
                                            "Espresso Draped Blouse", "Fluid neckline draping softens the upper frame with quiet sophistication.", "Espresso"),
                                    item(Fit.SLIM, Tone.DARK, Set.of(PETITE, TALL, BALANCED), Set.of(KNIT), 69000,
                                            "블랙 스퀘어넥 니트 톱", "각진 스퀘어 넥라인이 쇄골을 드러내 상체를 깔끔하고 시원해 보이게 합니다.", "블랙",
                                            "Black Square-Neck Knit Top", "A square neckline reveals the collarbones for a clean, open upper body.", "Black"),
                                    item(Fit.REGULAR, Tone.COOL, Set.of(CURVY, FULL), Set.of(), 79000,
                                            "네이비 랩 블라우스", "앞에서 교차되는 랩 디테일이 V라인을 만들고 허리선을 자연스럽게 잡아줍니다.", "네이비",
                                            "Navy Wrap Blouse", "A crossover wrap creates a V-line and gently defines the waist.", "Navy"))),
                            new LookSlot("BOTTOM", List.of(
                                    item(Fit.REGULAR, Tone.SOFT, Set.of(SLIM, BALANCED, TALL), Set.of(SKIRT), 99000,
                                            "크림 새틴 미디 스커트", "움직일 때마다 은은하게 빛나는 바이어스 컷 스커트가 골반 라인을 따라 유연하게 떨어집니다.", "크림",
                                            "Cream Satin Midi Skirt", "A bias-cut skirt catches subtle light in motion and skims smoothly over the hips.", "Cream"),
                                    item(Fit.RELAXED, Tone.DARK, Set.of(TALL, FULL, CURVY), Set.of(WIDE), 109000,
                                            "블랙 새틴 와이드 팬츠", "흐르듯 떨어지는 새틴 와이드 핏이 하체를 길고 매끄럽게 연출합니다.", "블랙",
                                            "Black Satin Wide-Leg Trousers", "Fluid satin in a wide cut makes the lower body look long and smooth.", "Black"),
                                    item(Fit.SLIM, Tone.COOL, Set.of(PETITE, BALANCED), Set.of(), 89000,
                                            "그레이 슬림 스트레이트 슬랙스", "군더더기 없는 슬림 라인이 다리를 곧고 길어 보이게 합니다.", "그레이",
                                            "Grey Slim Straight Trousers", "A clean slim line makes the legs look straight and long.", "Grey"))),
                            new LookSlot("SHOES", List.of(
                                    item(null, Tone.WARM, Set.of(PETITE, TALL, BALANCED), Set.of(HEELS), 119000,
                                            "미니멀 스트랩 뮬", "발등이 시원하게 드러나는 로우 힐 뮬로 종아리 라인을 길어 보이게 합니다.", "누드 베이지",
                                            "Minimal Strapped Mules", "Low-heeled mules with an open vamp create a sleek, elongated calf line.", "Nude Beige"),
                                    item(null, Tone.DARK, Set.of(TALL, FULL, CURVY), Set.of(), 89000,
                                            "블랙 포인티드 플랫", "뾰족한 앞코가 발끝까지 라인을 이어주어 힐 없이도 다리가 길어 보입니다.", "블랙",
                                            "Black Pointed Flats", "A pointed toe extends the line to your toes, lengthening the legs without a heel.", "Black"),
                                    item(null, Tone.COOL, Set.of(PETITE, SLIM), Set.of(HEELS), 129000,
                                            "실버 슬링백 키튼힐", "낮은 키튼힐과 은은한 실버 컬러가 발목을 가늘고 경쾌하게 보이게 합니다.", "실버",
                                            "Silver Slingback Kitten Heels", "A low kitten heel and soft silver make the ankles look slim and light.", "Silver")))
                    )
            )
    );

    public List<LookTemplate> looks() {
        return LOOKS;
    }

    private static CandidateItem item(Fit fit, Tone tone, Set<BodyTrait> flatters, Set<AvoidCategory> categories, int price,
                                      String koName, String koDesc, String koColor,
                                      String enName, String enDesc, String enColor) {
        return new CandidateItem(fit, tone, flatters, categories, price,
                new Localized(koName, enName),
                new Localized(koDesc, enDesc),
                new Localized(koColor, enColor));
    }
}
