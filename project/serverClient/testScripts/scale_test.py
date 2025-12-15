import cv2

destWidth = 800

for i in range(1,12):
    image = cv2.imread(f"../testPictures/test_bucket/original/{i}.jpg")
    shape = image.shape
    scale = destWidth / image.shape[1]
    newShape = (round(shape[1]*scale),round(shape[0]*scale))
    print(image.shape,scale,newShape)

    scaled_image = cv2.resize(image,(newShape))
    cv2.imwrite(f"../testPictures/test_bucket/scaled_800/{i}.jpg",scaled_image)