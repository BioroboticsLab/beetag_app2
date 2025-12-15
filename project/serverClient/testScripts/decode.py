from pipeline import Pipeline
from pipeline.objects import Filename, Positions, IDs, Orientations, Image
from pipeline.pipeline import get_auto_config
import cv2
import numpy as np
import matplotlib.pyplot as plt

# filename = "cam-5_20240822T161226.515229.618Z--20240822T161726.452706.198Z.jpg"
filename = "beetag_app.jpg"
image = cv2.imread(filename, cv2.IMREAD_GRAYSCALE)
cv2.imwrite(filename, image)
plt.imshow(image)
plt.show()


print(image.shape) 


pipeline = Pipeline([Filename],  # inputs
                    [IDs,Positions,Orientations],  # outputs
                    **get_auto_config())
results = pipeline([filename])


values = [results[x] for x in results.keys()]
print(values)
print(results)



for id,pos,orient in zip():
        print('{:20} {:10s.0f} {:10.3f}')





## detect_markers_in_video() bb_behaviour