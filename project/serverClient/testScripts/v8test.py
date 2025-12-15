from inference import get_model
import supervision as sv
from inference.core.utils.image_utils import load_image_bgr
import cv2
 
 

image = cv2.imread("./image_reduced.png")
# image = cv2.imread("beetag_app.jpg")
# image = cv2.imread("beetag_app_reduced.jpg")

# image = cv2.imread("cam-5_20240822T161226.515229.618Z--20240822T161726.452706.198Z.jpg")
# image = cv2.imread("image.png")
model = get_model(model_id="bee-qocmd/2")


results = model.infer(image)[0]

# lst = sv.LabelAnnotator._get_labels_text(results,None)
# print(lst)


res=[]
results = sv.Detections.from_inference(results)
for i in range(len(results.xyxy)):
    res.append([results.xyxy[i], results.data["class_name"][i]])
# print("Class_name" if ("class_name" in results.data) else "no Class_name")
print(res)  



annotator = sv.BoxAnnotator(thickness=4)
annotated_image = annotator.annotate(image, results)
annotator = sv.LabelAnnotator(text_scale=2, text_thickness=2)
annotated_image = annotator.annotate(annotated_image, results)
sv.plot_image(annotated_image)