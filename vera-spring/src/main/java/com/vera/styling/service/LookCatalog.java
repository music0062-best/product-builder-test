package com.vera.styling.service;

import com.vera.styling.domain.AvoidCategory;
import com.vera.styling.domain.BodyTrait;
import com.vera.styling.domain.CandidateItem;
import com.vera.styling.domain.Fit;
import com.vera.styling.domain.Gender;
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
 * Curated looks and their candidate garments, one catalog per {@link Gender}. Within a slot, the first candidate wins ties.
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

    private static final List<LookTemplate> MEN_LOOKS = List.of(
            new LookTemplate(
                    0,
                    "LOOK 01 · MODERN OFFICE",
                    "Tailored",
                    List.of(0, 2),
                    "/images/men/look-01-modern-office.svg",
                    new Localized("모던 오피스", "Modern Office"),
                    new Localized("남성 모던 오피스 AI 추천 코디 일러스트", "Men's Modern Office AI recommended outfit illustration"),
                    new Localized(
                            "구조감 있는 재킷과 정돈된 슬랙스를 매치해 신뢰감 있고 깔끔한 오피스 룩을 완성했습니다.",
                            "a structured jacket paired with clean trousers creates a sharp, trustworthy office look."),
                    new Localized(
                            "셔츠는 하의 안으로 깔끔하게 넣고 벨트와 슈즈 컬러를 맞추면 상·하체가 자연스럽게 이어집니다. 슬랙스 밑단은 구두 등에 살짝 닿는 하프 브레이크 기장을 추천합니다.",
                            "Tuck the shirt in neatly and match your belt to your shoes so the upper and lower body connect. A half-break hem that just touches the shoe keeps the line clean."),
                    List.of(
                            new LookSlot("OUTER", List.of(
                                    item(Fit.RELAXED, Tone.WARM, Set.of(TALL, BALANCED), Set.of(), 199000,
                                            "세미 오버핏 울 블레이저", "어깨선이 살짝 내려온 여유 있는 실루엣이 상체를 자연스럽고 넓어 보이게 합니다.", "카멜",
                                            "Semi-Oversized Wool Blazer", "A slightly dropped shoulder and easy cut make the upper body look naturally broad.", "Camel"),
                                    item(Fit.SLIM, Tone.DARK, Set.of(PETITE, SLIM), Set.of(), 169000,
                                            "숏 기장 싱글 재킷", "엉덩이 위에서 끝나는 짧은 기장이 상체를 컴팩트하게 정리해 다리를 길어 보이게 합니다.", "차콜",
                                            "Short Single-Breasted Jacket", "A length that ends above the seat keeps the torso compact and lengthens the legs.", "Charcoal"),
                                    item(Fit.REGULAR, Tone.COOL, Set.of(TALL, CURVY, FULL), Set.of(), 229000,
                                            "투버튼 네이비 수트 재킷", "깊은 V존과 각 잡힌 어깨가 세로 라인을 만들어 넓은 상체를 슬림하게 정돈합니다.", "네이비",
                                            "Two-Button Navy Suit Jacket", "A deep V-zone and structured shoulders build a vertical line that slims a broad upper body.", "Navy"))),
                            new LookSlot("TOP", List.of(
                                    item(Fit.REGULAR, Tone.SOFT, Set.of(BALANCED, SLIM), Set.of(), 59000,
                                            "화이트 옥스퍼드 셔츠", "형태가 잘 잡히는 옥스퍼드 원단이 셔츠 한 장만으로도 단정한 인상을 줍니다.", "화이트",
                                            "White Oxford Shirt", "Sturdy oxford cloth holds its shape for a crisp look even on its own.", "White"),
                                    item(Fit.SLIM, Tone.DARK, Set.of(PETITE, TALL, SLIM), Set.of(KNIT), 79000,
                                            "블랙 메리노 터틀넥", "목을 감싸는 얇은 메리노 터틀넥이 재킷 안에서 세련된 레이어링을 만듭니다.", "블랙",
                                            "Black Merino Turtleneck", "A fine merino turtleneck layers sleekly under a jacket.", "Black"),
                                    item(Fit.REGULAR, Tone.COOL, Set.of(CURVY, FULL), Set.of(), 55000,
                                            "라이트 블루 스트라이프 셔츠", "가는 세로 스트라이프가 시선을 위아래로 이끌어 상체를 한결 슬림해 보이게 합니다.", "라이트 블루",
                                            "Light Blue Striped Shirt", "Fine vertical stripes draw the eye up and down for a leaner torso.", "Light Blue"))),
                            new LookSlot("BOTTOM", List.of(
                                    item(Fit.REGULAR, Tone.DARK, Set.of(PETITE, BALANCED, SLIM), Set.of(), 89000,
                                            "테이퍼드 울 슬랙스", "허벅지는 여유 있고 발목으로 갈수록 좁아지는 라인이 다리를 길고 깔끔하게 보여줍니다.", "차콜",
                                            "Tapered Wool Trousers", "Room through the thigh narrowing to the ankle makes the legs look long and tidy.", "Charcoal"),
                                    item(Fit.RELAXED, Tone.WARM, Set.of(TALL, CURVY, FULL), Set.of(WIDE), 99000,
                                            "원턱 와이드 슬랙스", "허리의 원턱 주름이 허벅지에 여유를 주어 탄탄한 하체도 편안하고 매끈하게 커버합니다.", "토프",
                                            "Single-Pleat Wide Trousers", "A single front pleat adds room through the thigh to skim a solid lower body.", "Taupe"),
                                    item(Fit.SLIM, Tone.COOL, Set.of(SLIM, TALL), Set.of(), 79000,
                                            "그레이 슬림 스트레이트 슬랙스", "군더더기 없는 슬림 라인이 다리를 곧고 길어 보이게 합니다.", "그레이",
                                            "Grey Slim Straight Trousers", "A clean slim line makes the legs look straight and long.", "Grey")))
                    )
            ),
            new LookTemplate(
                    1,
                    "LOOK 02 · WEEKEND MINIMAL",
                    "Relaxed",
                    List.of(0, 1),
                    "/images/men/look-02-weekend-minimal.svg",
                    new Localized("위켄드 미니멀", "Weekend Minimal"),
                    new Localized("남성 위켄드 미니멀 AI 추천 코디 일러스트", "Men's Weekend Minimal AI recommended outfit illustration"),
                    new Localized(
                            "편안한 소재와 내추럴한 컬러로 힘을 뺀 듯 단정한 주말 무드를 연출했습니다.",
                            "easy fabrics and natural tones deliver a relaxed yet put-together weekend mood."),
                    new Localized(
                            "오버셔츠는 단추를 풀어 걸치고 소매를 두 번 접어 올리면 편안하면서도 무심한 멋이 살아납니다. 바지 밑단은 한 번 롤업해 발목을 살짝 드러내 보세요.",
                            "Wear the overshirt open and roll the sleeves twice for an effortless feel. A single cuff at the hem that shows a little ankle keeps it light."),
                    List.of(
                            new LookSlot("TOP", List.of(
                                    item(Fit.RELAXED, Tone.WARM, Set.of(SLIM, TALL, BALANCED), Set.of(), 69000,
                                            "샌드 코튼 오버셔츠", "도톰한 코튼 오버셔츠는 티셔츠 위에 아우터처럼 걸치기 좋고 어깨를 넓어 보이게 합니다.", "샌드 베이지",
                                            "Sand Cotton Overshirt", "A substantial cotton overshirt layers like a light jacket and broadens the shoulders.", "Sand Beige"),
                                    item(Fit.SLIM, Tone.SOFT, Set.of(PETITE, SLIM), Set.of(KNIT), 65000,
                                            "크림 니트 폴로", "짧은 기장과 몸에 맞는 핏이 상체를 컴팩트하게 정리해 다리가 길어 보입니다.", "크림",
                                            "Cream Knit Polo", "A short length and close fit keep the torso compact so the legs look longer.", "Cream"),
                                    item(Fit.RELAXED, Tone.COOL, Set.of(FULL, CURVY, TALL), Set.of(), 45000,
                                            "네이비 헤비웨이트 티셔츠", "두께감 있는 원단이 몸에 달라붙지 않아 상체 라인을 매끈하게 정리합니다.", "네이비",
                                            "Navy Heavyweight Tee", "A heavier fabric that doesn't cling smooths the upper-body line.", "Navy"))),
                            new LookSlot("BOTTOM", List.of(
                                    item(Fit.REGULAR, Tone.SOFT, Set.of(BALANCED, PETITE, TALL), Set.of(DENIM), 89000,
                                            "라이트 워시 스트레이트 데님", "허벅지부터 밑단까지 일자로 떨어지는 핏이 다리 라인을 곧게 보정합니다.", "라이트 블루",
                                            "Light-Wash Straight Denim", "A straight fall from thigh to hem keeps the leg line clean and straight.", "Light Blue"),
                                    item(Fit.RELAXED, Tone.DARK, Set.of(CURVY, FULL, TALL), Set.of(WIDE), 69000,
                                            "차콜 와이드 치노", "허리부터 여유 있게 떨어지는 와이드 핏이 탄탄한 하체를 자연스럽게 커버합니다.", "차콜",
                                            "Charcoal Wide Chinos", "A roomy wide leg from the waist naturally skims a solid lower body.", "Charcoal"),
                                    item(Fit.SLIM, Tone.WARM, Set.of(SLIM, PETITE), Set.of(), 59000,
                                            "카키 슬림 치노", "깔끔한 슬림 라인과 발목 기장이 가볍고 경쾌한 주말 룩을 만듭니다.", "카키",
                                            "Khaki Slim Chinos", "A clean slim line and ankle length make for a light, easy weekend look.", "Khaki"))),
                            new LookSlot("SHOES", List.of(
                                    item(null, Tone.WARM, Set.of(BALANCED, TALL, CURVY), Set.of(), 139000,
                                            "브라운 스웨이드 로퍼", "부드러운 브라운 스웨이드가 캐주얼한 룩에 단정한 무게감을 더합니다.", "브라운",
                                            "Brown Suede Loafers", "Soft brown suede adds a neat, grounded finish to a casual look.", "Brown"),
                                    item(null, Tone.SOFT, Set.of(PETITE, SLIM, FULL), Set.of(), 99000,
                                            "화이트 레더 스니커즈", "깨끗한 화이트 컬러가 룩 전체를 가볍게 만들어 캐주얼한 무드를 완성합니다.", "화이트",
                                            "White Leather Sneakers", "Clean white keeps the whole look light and completes a casual mood.", "White"),
                                    item(null, Tone.COOL, Set.of(TALL, FULL), Set.of(), 59000,
                                            "그레이 캔버스 스니커즈", "낮은 캔버스 스니커즈가 편안하면서도 군더더기 없는 실루엣을 만듭니다.", "라이트 그레이",
                                            "Grey Canvas Sneakers", "Low-profile canvas sneakers stay comfortable and keep the silhouette clean.", "Light Grey")))
                    )
            ),
            new LookTemplate(
                    2,
                    "LOOK 03 · EVENING DATE",
                    "Evening",
                    List.of(0, 1),
                    "/images/men/look-03-evening-date.svg",
                    new Localized("이브닝 데이트", "Evening Date"),
                    new Localized("남성 이브닝 데이트 AI 추천 코디 일러스트", "Men's Evening Date AI recommended outfit illustration"),
                    new Localized(
                            "부드러운 소재와 차분한 컬러로 저녁 약속에 어울리는 세련된 분위기를 강조했습니다.",
                            "soft fabrics and quiet colors bring out a refined mood made for evening plans."),
                    new Localized(
                            "가죽 스트랩 시계 하나만 더해 포인트를 주세요. 상·하의 컬러 대비를 줄이면 한층 차분하고 세련된 무드가 됩니다.",
                            "Add a single leather-strap watch as your accent. Keeping contrast between top and bottom low makes the mood calmer and more refined."),
                    List.of(
                            new LookSlot("TOP", List.of(
                                    item(Fit.RELAXED, Tone.WARM, Set.of(SLIM, BALANCED, CURVY), Set.of(), 89000,
                                            "에스프레소 오픈칼라 셔츠", "부드럽게 떨어지는 소재와 오픈 칼라가 여유 있으면서도 분위기 있는 상체를 만듭니다.", "에스프레소",
                                            "Espresso Camp-Collar Shirt", "A fluid fabric and open collar give the upper body an easy, moody presence.", "Espresso"),
                                    item(Fit.SLIM, Tone.DARK, Set.of(PETITE, TALL, BALANCED), Set.of(KNIT), 89000,
                                            "블랙 니트 폴로", "몸에 맞는 니트 폴로가 상체 라인을 깔끔하게 드러내 단정한 저녁 룩을 완성합니다.", "블랙",
                                            "Black Knit Polo", "A close-fitting knit polo shows a clean upper-body line for a polished evening look.", "Black"),
                                    item(Fit.REGULAR, Tone.COOL, Set.of(CURVY, FULL), Set.of(), 79000,
                                            "네이비 밴드칼라 셔츠", "칼라 없는 밴드 넥이 목선을 길어 보이게 하고 상체를 가볍게 정리합니다.", "네이비",
                                            "Navy Band-Collar Shirt", "A collarless band neck lengthens the neckline and lightens the upper body.", "Navy"))),
                            new LookSlot("BOTTOM", List.of(
                                    item(Fit.REGULAR, Tone.SOFT, Set.of(SLIM, BALANCED, TALL), Set.of(), 99000,
                                            "크림 울 스트레이트 팬츠", "밝은 크림 컬러의 스트레이트 팬츠가 하체에 볼륨을 더하고 세련된 대비를 만듭니다.", "크림",
                                            "Cream Wool Straight Trousers", "Light cream straight trousers add lower-body presence and a refined contrast.", "Cream"),
                                    item(Fit.RELAXED, Tone.DARK, Set.of(TALL, FULL, CURVY), Set.of(WIDE), 109000,
                                            "블랙 원턱 와이드 팬츠", "흐르듯 떨어지는 와이드 핏이 하체를 길고 매끈하게 연출합니다.", "블랙",
                                            "Black Pleated Wide Trousers", "A fluid wide leg makes the lower body look long and smooth.", "Black"),
                                    item(Fit.SLIM, Tone.COOL, Set.of(PETITE, BALANCED), Set.of(), 89000,
                                            "그레이 슬림 크롭 슬랙스", "복숭아뼈 위로 떨어지는 크롭 기장이 발목을 드러내 다리를 길어 보이게 합니다.", "그레이",
                                            "Grey Slim Cropped Trousers", "A cropped length that ends above the ankle bone shows the ankle and lengthens the legs.", "Grey"))),
                            new LookSlot("SHOES", List.of(
                                    item(null, Tone.WARM, Set.of(PETITE, TALL, BALANCED), Set.of(), 159000,
                                            "다크 브라운 첼시 부츠", "굽이 살짝 있는 첼시 부츠가 자연스럽게 키를 보완하고 발목 라인을 깔끔하게 정리합니다.", "다크 브라운",
                                            "Dark Brown Chelsea Boots", "A slight heel adds subtle height and keeps the ankle line clean.", "Dark Brown"),
                                    item(null, Tone.DARK, Set.of(TALL, FULL, CURVY), Set.of(), 149000,
                                            "블랙 더비 슈즈", "둥근 앞코와 탄탄한 갑피가 하체에 무게감을 주어 안정적인 비율을 만듭니다.", "블랙",
                                            "Black Derby Shoes", "A rounded toe and sturdy upper ground the lower body for steady proportions.", "Black"),
                                    item(null, Tone.COOL, Set.of(PETITE, SLIM), Set.of(), 129000,
                                            "그레이 스웨이드 로퍼", "가벼운 그레이 스웨이드가 발끝까지 톤을 이어 다리 라인을 길어 보이게 합니다.", "그레이",
                                            "Grey Suede Loafers", "Light grey suede carries the tone to your toes and lengthens the leg line.", "Grey")))
                    )
            )
    );

    /** Women's looks, kept for callers that predate gender support. */
    public List<LookTemplate> looks() {
        return LOOKS;
    }

    public List<LookTemplate> looks(Gender gender) {
        return gender == Gender.MEN ? MEN_LOOKS : LOOKS;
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
